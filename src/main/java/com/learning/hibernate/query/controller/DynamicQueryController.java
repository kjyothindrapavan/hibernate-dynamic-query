package com.learning.hibernate.query.controller;

import com.learning.hibernate.query.dto.SearchDTO;
import com.learning.hibernate.query.entity.User;
import com.learning.hibernate.query.search.Search;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/query")
public class DynamicQueryController {

    @Autowired
    private SessionFactory sessionFactory;

    @GetMapping
    public List<User> executeSelectQuery(@RequestBody SearchDTO searchDTO) {
        Search<User> search = new Search<>(sessionFactory, User.class);
        search.eq(searchDTO.getProperty(), searchDTO.getValue());
        return search.execute();
    }

    @GetMapping("/propertyin")
    public List<User> executePropertyInQuery() {
        Search<User> search = new Search<>(sessionFactory, User.class);
        search.eq("name", "pavan");
        Search<User> actualSearch = new Search<>(sessionFactory, User.class);
        actualSearch.propertyIn("name", search);
        return actualSearch.execute();
    }
}
