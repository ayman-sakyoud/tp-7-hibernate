package org.example;

import com.example.service.DataInitService;
import com.example.service.PerformanceTestService;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class App {
    public static void main(String[] args) {
        EntityManagerFactory factory = Persistence.createEntityManagerFactory("hibernate-performance");

        try {
            DataInitService initializer = new DataInitService(factory);
            initializer.initData();

            PerformanceTestService tester = new PerformanceTestService(factory);

            System.out.println("\n>>> EVALUATION DES PERFORMANCES ORM >>>");

            tester.testN1Problem();
            tester.testJoinFetch();
            tester.testEntityGraph();
            tester.testSecondLevelCache();

        } finally {
            factory.close();
        }
    }
}