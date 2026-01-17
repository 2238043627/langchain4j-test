package com.bald.langchain4jai.entity;

import jakarta.annotation.security.DeclareRoles;
import jdk.jfr.Description;
import lombok.Data;

/**
 * @author Bald
 * @date 2026/1/14 20:04
 */
@Data
public class Person {
    @Description("人的姓名")
    private String name;

    @Description("年龄")
    private int age;

    @Description("职业")
    private String occupation;
}
