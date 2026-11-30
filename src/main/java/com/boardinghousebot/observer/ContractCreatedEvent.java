package com.boardinghousebot.observer;

import com.boardinghousebot.domain.contract.Contract;

/**
 * Mang hợp đồng vừa tạo đến các thành phần lắng nghe sự kiện.
 */
public class ContractCreatedEvent {
    private final Contract contract;

    public ContractCreatedEvent(Contract contract) {
        this.contract = contract;
    }

    public Contract getContract() {
        return contract;
    }
}
