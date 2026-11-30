package com.boardinghousebot.observer;

import com.boardinghousebot.domain.contract.Contract;

/**
 * Thông báo hợp đồng đã kết thúc cho các thành phần lắng nghe sự kiện.
 */
public record ContractEndedEvent(Contract contract) {
}
