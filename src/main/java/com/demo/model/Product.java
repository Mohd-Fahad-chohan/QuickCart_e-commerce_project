package com.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="productt")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	  public Integer id;
	@Column(length = 500)
	public String title;

	@Column(length = 5000)
	public String description;

	public String category;

	public Double price;

	public int stock;
	
	public int discount;
	
	public double discountprice;

	public String image;
	
	public Boolean isActive;

	
}
