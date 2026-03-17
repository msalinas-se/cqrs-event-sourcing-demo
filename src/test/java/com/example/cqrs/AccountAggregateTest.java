package com.example.cqrs;

import com.example.cqrs.domain.aggregate.AccountAggregate;
import com.example.cqrs.domain.event.DomainEvent;
import com.example.cqrs.domain.event.MoneyDepositedEvent;
import com.example.cqrs.domain.event.MoneyWithdrawnEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class AccountAggregateTest {

    @Test
    void shouldOpenAccountWithInitialBalance() {
        AccountAggregate account = AccountAggregate.open(
                "acc-1", "owner-1", "Mario Salinas",
                new BigDecimal("1000.00"), "USD");

        assertThat(account.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(account.isClosed()).isFalse();
        assertThat(account.getVersion()).isEqualTo(1);
        assertThat(account.getUncommittedEvents()).hasSize(1);
    }

    @Test
    void shouldDepositMoney() {
        AccountAggregate account = AccountAggregate.open(
                "acc-1", "owner-1", "Mario", new BigDecimal("500.00"), "USD");
        account.clearUncommittedEvents();

        account.deposit(new BigDecimal("250.00"), "Salary");

        assertThat(account.getBalance()).isEqualByComparingTo("750.00");
        assertThat(account.getUncommittedEvents()).hasSize(1);
        assertThat(account.getUncommittedEvents().get(0)).isInstanceOf(MoneyDepositedEvent.class);
    }

    @Test
    void shouldWithdrawMoney() {
        AccountAggregate account = AccountAggregate.open(
                "acc-1", "owner-1", "Mario", new BigDecimal("500.00"), "USD");
        account.clearUncommittedEvents();

        account.withdraw(new BigDecimal("200.00"), "Rent");

        assertThat(account.getBalance()).isEqualByComparingTo("300.00");
        assertThat(account.getUncommittedEvents().get(0)).isInstanceOf(MoneyWithdrawnEvent.class);
    }

    @Test
    void shouldRejectWithdrawalWithInsufficientFunds() {
        AccountAggregate account = AccountAggregate.open(
                "acc-1", "owner-1", "Mario", new BigDecimal("100.00"), "USD");

        assertThatThrownBy(() -> account.withdraw(new BigDecimal("500.00"), "Too much"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient funds");
    }

    @Test
    void shouldReconstituteStateFromEvents() {
        // Build the event history
        AccountAggregate original = AccountAggregate.open(
                "acc-1", "owner-1", "Mario", new BigDecimal("1000.00"), "USD");
        original.deposit(new BigDecimal("500.00"), "Bonus");
        original.withdraw(new BigDecimal("200.00"), "Bills");

        List<DomainEvent> events = original.getUncommittedEvents();

        // Reconstitute from events — simulates loading from the event store
        AccountAggregate reconstituted = AccountAggregate.reconstitute(events);

        assertThat(reconstituted.getBalance()).isEqualByComparingTo("1300.00");
        assertThat(reconstituted.getVersion()).isEqualTo(3);
        assertThat(reconstituted.getUncommittedEvents()).isEmpty();
    }

    @Test
    void shouldNotAllowOperationsOnClosedAccount() {
        AccountAggregate account = AccountAggregate.open(
                "acc-1", "owner-1", "Mario", new BigDecimal("500.00"), "USD");
        account.close("Customer request");

        assertThatThrownBy(() -> account.deposit(new BigDecimal("100.00"), "Late deposit"))
                .isInstanceOf(IllegalStateException.class);
    }
}
