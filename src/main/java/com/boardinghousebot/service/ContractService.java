package com.boardinghousebot.service;

import com.boardinghousebot.domain.audit.AuditAction;
import com.boardinghousebot.domain.contract.Contract;
import com.boardinghousebot.domain.contract.ContractStatus;
import com.boardinghousebot.domain.room.Room;
import com.boardinghousebot.domain.user.Role;
import com.boardinghousebot.domain.user.User;
import com.boardinghousebot.exception.BusinessException;
import com.boardinghousebot.repository.ContractRepository;
import com.boardinghousebot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import com.boardinghousebot.observer.ContractCreatedEvent;
import com.boardinghousebot.observer.ContractEndedEvent;

/**
 * Quản lý vòng đời hợp đồng, quyền xem theo người đứng tên và việc kết thúc cư trú khi trả phòng.
 */
@Service
public class ContractService {

    private static final Logger log = LoggerFactory.getLogger(ContractService.class);

    @org.springframework.beans.factory.annotation.Autowired
    private com.boardinghousebot.repository.UtilityCycleRepository utilityCycles;

    private final ContractRepository contractRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final AuditLogService auditLogService;
    private final ApplicationEventPublisher eventPublisher;
    private final RoomStayService roomStayService;
    private final RoomService roomService;
    private final NotificationService notificationService;

    public ContractService(ContractRepository contractRepository,
                           UserRepository userRepository,
                           AuthorizationService authorizationService,
                           AuditLogService auditLogService,
                           ApplicationEventPublisher eventPublisher,
                           RoomStayService roomStayService,
                           RoomService roomService,
                           NotificationService notificationService) {
        this.contractRepository = contractRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
        this.auditLogService = auditLogService;
        this.eventPublisher = eventPublisher;
        this.roomStayService = roomStayService;
        this.roomService = roomService;
        this.notificationService = notificationService;
    }

    // Kiểm tra LANDLORD, người đứng tên thuộc MEMBER, đã có phòng và chưa trùng hợp đồng ACTIVE.
    // Lưu điều khoản đã thỏa thuận, bắt đầu hộp thư mới cho người ở phòng và phát sự kiện tạo hợp đồng.
    @Transactional
    public Contract createContract(Long landlordTelegramId, Long memberTelegramId, LocalDate startDate, LocalDate endDate, BigDecimal monthlyRent, BigDecimal deposit) {
        return createContract(landlordTelegramId, memberTelegramId, startDate, endDate, monthlyRent, deposit, null);
    }

    // Kiểm tra LANDLORD, người đứng tên thuộc MEMBER, đã có phòng và chưa trùng hợp đồng ACTIVE.
    // Lưu điều khoản đã thỏa thuận, bắt đầu hộp thư mới cho người ở phòng và phát sự kiện tạo hợp đồng.
    @Transactional
    public Contract createContract(Long landlordTelegramId, Long memberTelegramId, LocalDate startDate, LocalDate endDate, BigDecimal monthlyRent, BigDecimal deposit, Long expectedRoomId) {
        User landlord = userRepository.findByTelegramId(landlordTelegramId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng."));
        authorizationService.requireLandlord(landlord);

        User member = userRepository.findByTelegramId(memberTelegramId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người thuê."));

        if (member.getRole() != Role.MEMBER) {
            throw new BusinessException("Chỉ MEMBER mới có thể tạo hợp đồng thuê.");
        }

        Room room = member.getRoom();
        // expectedRoomId là phòng đã chọn trên màn hình trước; kiểm tra lại để tránh callback cũ tạo sai hợp đồng.
        if (room == null) {
            throw new BusinessException("Người thuê chưa được xếp vào phòng nào.");
        }
        if (expectedRoomId != null && !expectedRoomId.equals(room.getId())) {
            throw new BusinessException("Người thuê không còn ở phòng đã chọn. Vui lòng tạo lại hợp đồng.");
        }

        if (contractRepository.existsByMemberTelegramIdAndStatus(memberTelegramId, ContractStatus.ACTIVE)) {
            throw new BusinessException("Người thuê này đã có hợp đồng đang hiệu lực.");
        }

        if (contractRepository.existsByRoomIdAndStatus(room.getId(), ContractStatus.ACTIVE)) {
            throw new BusinessException("Phòng " + room.getRoomNumber() + " đã có hợp đồng đang hiệu lực.");
        }

        validateContractInputs(startDate, endDate, monthlyRent, deposit);

        Contract contract = new Contract(member, room, startDate, endDate, monthlyRent, deposit);
        Contract savedContract = contractRepository.save(contract);

        auditLogService.logAction(landlordTelegramId, AuditAction.LANDLORD_CREATE_CONTRACT,
                "Landlord " + landlordTelegramId + " tạo hợp đồng cho member " + memberTelegramId + " ở phòng " + room.getRoomNumber());
        log.info("Created contract ID={} for Member {} in Room {}", savedContract.getId(), memberTelegramId, room.getRoomNumber());

        // Bắt đầu đợt thuê mới thì xóa hộp thư của đợt thuê cũ của mọi MEMBER trong phòng.
        userRepository.findByRoomId(room.getId()).stream().filter(user -> user.getRole() == Role.MEMBER)
                .forEach(user -> notificationService.clearNotificationsForUser(user.getTelegramId()));
        eventPublisher.publishEvent(new ContractCreatedEvent(savedContract));

        return savedContract;
    }

    // Chỉ sửa hợp đồng chưa kết thúc sau khi kiểm tra ngày, tiền thuê và tiền cọc.
    // Lịch điện nước chỉ điều chỉnh ở bản nháp phù hợp; các kỳ đã chốt được giữ nguyên.
    @Transactional
    public Contract updateContract(Long landlordTelegramId, Long contractId, LocalDate newStartDate, LocalDate newEndDate, BigDecimal newMonthlyRent, BigDecimal newDeposit) {
        User landlord = userRepository.findByTelegramId(landlordTelegramId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng."));
        authorizationService.requireLandlord(landlord);

        Contract contract = contractRepository.findByIdWithDetails(contractId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hợp đồng."));

        if (contract.getStatus() == ContractStatus.ENDED) {
            throw new BusinessException("Không thể chỉnh sửa hợp đồng đã kết thúc.");
        }

        validateContractInputs(newStartDate, newEndDate, newMonthlyRent, newDeposit);

        // Chỉ dời lịch của kỳ còn nháp; hóa đơn và kỳ đã chốt là dữ liệu lịch sử.
        if(utilityCycles!=null) {
            for(var cycle:utilityCycles.findByContractIdOrderByIdDesc(contractId)) {
                // Bỏ qua kỳ đã chốt để thay đổi hợp đồng không viết lại lịch sử chỉ số và tiền điện nước.
                if(cycle.isFinalized()) continue;
                if(cycle.isBaseline()) {
                    cycle.setPeriodStart(newStartDate); cycle.setPeriodEnd(newStartDate); cycle.setPlannedEnd(newStartDate);
                    cycle.setReadingDate(newStartDate);
                } else if(!cycle.isAdjusted()) {
                    if(cycle.getPeriodStart().isBefore(newStartDate) || !newEndDate.isAfter(cycle.getPeriodStart()))
                        throw new BusinessException("Ngày mới mâu thuẫn với kỳ điện nước đang nhập. Vui lòng kiểm tra mốc chỉ số trước.");
                    var end=com.boardinghousebot.util.BillingDates.next(newStartDate,cycle.getPeriodStart());
                    if(newEndDate.isBefore(end)) end=newEndDate;
                    cycle.setPeriodEnd(end); cycle.setPlannedEnd(end); cycle.setRent(newMonthlyRent);
                }
                utilityCycles.save(cycle);
            }
        }
        contract.setStartDate(newStartDate);
        contract.setEndDate(newEndDate);
        contract.setMonthlyRent(newMonthlyRent);
        contract.setDeposit(newDeposit);

        Contract updatedContract = contractRepository.save(contract);

        auditLogService.logAction(landlordTelegramId, AuditAction.LANDLORD_UPDATE_CONTRACT,
                "Landlord " + landlordTelegramId + " cập nhật hợp đồng ID " + contractId);
        log.info("Updated contract ID={}", contractId);

        return updatedContract;
    }

    // Chuyển hợp đồng sang ENDED, ghi nhật ký và phát sự kiện trước khi đóng cư trú.
    // Đưa toàn bộ MEMBER hiện ở phòng ra khỏi phòng trong cùng giao dịch và dọn hộp thư đợt thuê.
    @Transactional
    public Contract endContract(Long landlordTelegramId, Long contractId) {
        User landlord = userRepository.findByTelegramId(landlordTelegramId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng."));
        authorizationService.requireLandlord(landlord);

        Contract contract = contractRepository.findByIdWithDetails(contractId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hợp đồng."));

        if (contract.getStatus() == ContractStatus.ENDED) {
            throw new BusinessException("Hợp đồng này đã kết thúc.");
        }

        contract.setStatus(ContractStatus.ENDED);
        Contract savedContract = contractRepository.save(contract);

        auditLogService.logAction(landlordTelegramId, AuditAction.LANDLORD_END_CONTRACT,
                "Landlord " + landlordTelegramId + " kết thúc hợp đồng ID " + contractId);
        log.info("Ended contract ID={}", contractId);

        eventPublisher.publishEvent(new ContractEndedEvent(savedContract));

        // Notify the current residents before closing their residence records.
        // Lấy danh sách trước khi gỡ từng người vì thao tác gỡ làm thay đổi quan hệ phòng.
        var residents = userRepository.findByRoomId(contract.getRoom().getId()).stream()
                .filter(user -> user.getRole() == Role.MEMBER).toList();
        for (var resident : residents) {
            roomService.removeMemberFromRoom(landlordTelegramId, resident.getTelegramId(), contract.getRoom().getId());
            notificationService.clearNotificationsForUser(resident.getTelegramId());
        }
        notificationService.clearNotificationsForUser(contract.getMember().getTelegramId());

        return savedContract;
    }

    @Transactional(readOnly = true)
    public List<Contract> getAllContracts() {
        return contractRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public boolean hasActiveContractForRoom(Long roomId) {
        return contractRepository.existsByRoomIdAndStatus(roomId, ContractStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<Contract> getActiveContracts() {
        return contractRepository.findByStatusWithDetails(ContractStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<Contract> getEndedContracts() {
        return contractRepository.findByStatusWithDetails(ContractStatus.ENDED);
    }

    @Transactional(readOnly = true)
    public Contract getContractById(Long contractId) {
        return contractRepository.findByIdWithDetails(contractId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hợp đồng."));
    }

    // LANDLORD được xem hợp đồng; MEMBER phải đúng người đứng tên hợp đồng cần đọc.
    // Việc ở cùng phòng không tự cấp quyền xem đầy đủ điều khoản hợp đồng của người khác.
    @Transactional(readOnly = true)
    public Contract getContractForUser(User viewer, Long contractId) {
        Contract contract = getContractById(contractId);
        if (viewer.getRole() != Role.LANDLORD) {
            authorizationService.requireMember(viewer);
            boolean ownHistory = contract.getStatus() == ContractStatus.ENDED
                    && viewer.getTelegramId().equals(contract.getMember().getTelegramId());
            boolean currentRoomContract = contract.getStatus() == ContractStatus.ACTIVE
                    && roomStayService.getCurrentRoom(viewer.getTelegramId())
                    .filter(room -> room.getId().equals(contract.getRoom().getId())).isPresent();
            if (!ownHistory && !currentRoomContract) {
                throw new BusinessException("Bạn không có quyền xem hợp đồng này.");
            }
        }
        return contract;
    }

    @Transactional(readOnly = true)
    public Optional<Contract> getCurrentRoomActiveContract(Long memberTelegramId) {
        return roomStayService.getCurrentRoom(memberTelegramId)
                .flatMap(room -> contractRepository.findActiveContractByRoomId(room.getId()));
    }

    @Transactional(readOnly = true)
    public Optional<Contract> getMemberActiveContract(Long memberTelegramId) {
        User member = userRepository.findByTelegramId(memberTelegramId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng."));
        authorizationService.requireMember(member);
        return contractRepository.findActiveContractByMemberTelegramId(memberTelegramId);
    }

    @Transactional(readOnly = true)
    public List<Contract> getExpiringContracts(int daysThreshold) {
        LocalDate today = LocalDate.now();
        LocalDate targetDate = today.plusDays(daysThreshold);
        return contractRepository.findExpiringContracts(today, targetDate);
    }

    // Tập trung kiểm tra thứ tự ngày và giới hạn tiền của hợp đồng.
    // Cả tạo mới và cập nhật dùng chung quy tắc để tránh khác biệt giữa các lối gọi.
    private void validateContractInputs(LocalDate startDate, LocalDate endDate, BigDecimal monthlyRent, BigDecimal deposit) {
        if (startDate == null) {
            throw new BusinessException("Ngày bắt đầu không được để trống.");
        }
        if (endDate == null) {
            throw new BusinessException("Ngày kết thúc không được để trống.");
        }
        if (!endDate.isAfter(startDate)) {
            throw new BusinessException("Ngày kết thúc phải sau ngày bắt đầu.");
        }
        if (monthlyRent == null || monthlyRent.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Giá thuê phải lớn hơn 0.");
        }
        if (deposit == null || deposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Tiền cọc không được nhỏ hơn 0.");
        }
    }
}
