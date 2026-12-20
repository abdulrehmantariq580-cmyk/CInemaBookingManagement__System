/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cinemabooking.cinemabookingsystem;

/**
 *
 * @author hp
 */
public class Manager extends employee{
    String department;
    @Override
    void print_employeeinfo(){
        System.out.println("Name: "+this.name);
        System.out.println("Id: "+employee_id);
        System.out.println("salary: "+salary);
        System.out.println("Department:: "+department);

    }

}
