package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.banking.enums.GoalStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "savings")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Savings {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "goal_id")
	public Long goalId;
	
	@Column(name = "goal_name")
	private String goalName;
	
	@Column(name = "targeted_amount")
	private BigDecimal targetedAmount;
	
	@Column(name = "current_amount")
	private BigDecimal currentAmount;
	
	@Column(name = "targeted_date")
	private LocalDate targetedDate;
	
	@Column(name = "goal_status")
	@Enumerated(EnumType.STRING)
	private GoalStatus goalStatus;
	
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "account_id")
	private Account account;
	
	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "customer_id")
	private Customer customer;

	public Savings(Customer customer, String goalName, BigDecimal targetedAmount, BigDecimal currentAmount,
			LocalDate targetedDate, GoalStatus goalStatus, LocalDateTime createdAt, LocalDateTime updatedAt) {
		super();
		this.customer = customer;
		this.goalName = goalName;
		this.targetedAmount = targetedAmount;
		this.currentAmount = currentAmount;
		this.targetedDate = targetedDate;
		this.goalStatus = goalStatus;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}
	
	
}
