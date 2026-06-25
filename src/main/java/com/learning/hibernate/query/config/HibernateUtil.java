package com.learning.hibernate.query.config;

import org.hibernate.SessionFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

public class HibernateUtil implements ApplicationContextAware {
    private static ApplicationContext applicationContext;
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        HibernateUtil.applicationContext = applicationContext;
    }

    public static SessionFactory getSessionFactory() {
        return applicationContext.getBean(SessionFactory.class);
    }
}
