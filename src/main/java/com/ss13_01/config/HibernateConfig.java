package com.ss13_01.config;

import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

//
//Phần 1 — Phân tích lỗi
//1. Vì sao thiếu hibernate.dialect thì Hibernate không chạy được?
//
//Hibernate cần biết bạn đang dùng loại Database nào để nó sinh ra câu lệnh SQL phù hợp.
//
//Ví dụ:
//
//MySQL dùng:
//AUTO_INCREMENT
//PostgreSQL dùng:
//SERIAL
//
//Mỗi Database có:
//
//cú pháp SQL khác nhau
//kiểu dữ liệu khác nhau
//cách tạo khóa chính khác nhau
//
//Nên Hibernate phải biết:
//
//        “Tôi đang làm việc với MySQL hay PostgreSQL?”
//
//Thuộc tính này chính là:
//
//hibernate.dialect
//
//Ví dụ:
//
//MySQL
//hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
//        PostgreSQL
//hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
//
//Nếu thiếu dòng này:
//
//Hibernate không biết phải sinh SQL kiểu gì nên báo lỗi:
//
//Hibernate Dialect must be explicitly set
//2. Thuộc tính nào giúp Hibernate tự tạo bảng?
//
//Đó là:
//
//hibernate.hbm2ddl.auto
//
//Thuộc tính này bảo Hibernate:
//
//        “Hãy tự tạo/update bảng dựa trên Entity Java”
//
//Các giá trị thường dùng
//Giá trị	Ý nghĩa
//create	Xóa bảng cũ → tạo mới
//update	Cập nhật bảng nếu thiếu
//create-drop	Tạo khi chạy, xóa khi tắt
//validate	Kiểm tra cấu trúc
//none	Không làm gì
@Configuration
@EnableTransactionManagement
@ComponentScan(basePackages = "com.ss13_01")
public class HibernateConfig {

    // =========================
    // 1. Kết nối Database
    // =========================
    @Bean
    public DataSource dataSource() {

        DriverManagerDataSource ds = new DriverManagerDataSource();

        // Driver MySQL
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");

        // URL database
        ds.setUrl("jdbc:mysql://localhost:3306/pharmacy_db");

        // Username
        ds.setUsername("root");

        // Password
        ds.setPassword("123456");

        return ds;
    }

    // =========================
    // 2. SessionFactory
    // =========================
    @Bean
    public LocalSessionFactoryBean sessionFactory() {

        LocalSessionFactoryBean factory =
                new LocalSessionFactoryBean();

        // Gắn datasource
        factory.setDataSource(dataSource());

        // Quét package chứa Entity
        factory.setPackagesToScan("com.ss13_01.entity");

        // Hibernate properties
        Properties props = new Properties();

        // Dialect MySQL
        props.put(
                "hibernate.dialect",
                "org.hibernate.dialect.MySQL8Dialect"
        );

        // Tự động tạo/update bảng
        props.put(
                "hibernate.hbm2ddl.auto",
                "update"
        );

        // Hiện SQL ra console
        props.put(
                "hibernate.show_sql",
                "true"
        );

        // Format SQL đẹp hơn
        props.put(
                "hibernate.format_sql",
                "true"
        );

        factory.setHibernateProperties(props);

        return factory;
    }

    // =========================
    // 3. Transaction Manager
    // =========================
    @Bean
    public HibernateTransactionManager transactionManager(
            SessionFactory sessionFactory) {

        HibernateTransactionManager tx =
                new HibernateTransactionManager();

        tx.setSessionFactory(sessionFactory);

        return tx;
    }
}
