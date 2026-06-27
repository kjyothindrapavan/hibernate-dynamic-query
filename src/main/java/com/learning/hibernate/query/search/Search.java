package com.learning.hibernate.query.search;

import com.learning.hibernate.query.entity.User;
import jakarta.persistence.criteria.*;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.sqm.tree.expression.AbstractSqmExpression;
import org.hibernate.query.sqm.tree.select.SqmSubQuery;

import java.util.ArrayList;
import java.util.List;

public class Search<T> {

    private final SessionFactory sessionFactory;
    private final Class<T> targetClass;
    private final CriteriaBuilder criteriaBuilder;
    private final Root<T> root;
    public final CriteriaQuery<T> query;

    private final List<PredicateFactory> predicateFactories = new ArrayList<>();

    public Search(SessionFactory sessionFactory, Class<T> targetClass) {
        this.sessionFactory = sessionFactory;
        this.targetClass = targetClass;
        this.criteriaBuilder = sessionFactory.getCriteriaBuilder();
        this.query = criteriaBuilder.createQuery(this.targetClass);
        this.root = query.from(this.targetClass);
    }

    public Search<T> eq(String property, String value) {
        this.predicateFactories.add((cb, f) -> cb.equal(root.get(property), value));
        return this;
    }

    public <U> Search<T> propertyIn(String propertyName, Search<U> search) {
        predicateFactories.add((cb, from) -> {
            Class<?> propertyType = from.get(propertyName).getJavaType();
            SqmSubQuery<?> subQuery = (SqmSubQuery<?>) query.subquery(propertyType);
            Root<U> subRoot = subQuery.from(search.targetClass);
            subQuery.select(subRoot.get(propertyName));
            Predicate[] subpreds = search.predicateFactories.stream()
                    .map(f -> f.create(cb, subRoot))
                    .toArray(Predicate[]::new);
            if(subpreds.length > 0) {
                subQuery.where(subpreds);
            }
            return cb.in(from.get(propertyName)).in(subQuery);
        });
        return this;
    }

    private CriteriaQuery<?> buildQuery() {
        if(!predicateFactories.isEmpty()) {
            Predicate[] predicates = predicateFactories.stream()
                    .map(f -> f.create(criteriaBuilder, root))
                    .toArray(Predicate[]::new);
            query.where(criteriaBuilder.and(predicates));
        }
        return query;
    }



    public List<T> execute() {
        try (Session session = sessionFactory.openSession()) {
//            query.select(root).where(predicateFactories.toArray(new Predicate[0]));
            buildQuery();
            return session.createQuery(query).getResultList();
        }
    }
}

@FunctionalInterface
interface PredicateFactory {
    Predicate create(CriteriaBuilder criteriaBuilder, From<?,?> from);
}
