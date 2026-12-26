package com.example.parcel.locker;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
@Entity
@Table(name="locker")
public class Locker{
	public enum Size{ small, medium , large}
	public enum Status{available , occupied}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

    @NotNull(message="size is required")
	@Enumerated(EnumType.STRING)
	private Size size;

    @Enumerated(EnumType.STRING)
    private Status status=Status.available;
    

    //getter and setter

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id=id;
    }
    public Size getSize(){
        return size;
    }
    public void setSize(Size size){
        this.size= size;
    }
    public Status getStatus(){
        return status;
    }
    public void setStatus(Status status){
        this.status= status;
    }
    

}
