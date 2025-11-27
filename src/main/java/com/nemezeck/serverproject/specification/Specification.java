package com.nemezeck.serverproject.specification;
import com.nemezeck.serverproject.entity.SchoolClass;
import java.util.function.Predicate;


/**
 * Specification Pattern
 *
 * Encapsulates business rules/criteria in reusable objects
 * Can be combined using AND, OR, NOT operations
 *
 * Benefits:
 * - Reusable business rules
 * - Composable criteria
 * - Testable in isolation
 * - Keeps business logic out of repositories
 */
public interface Specification<T> {

    boolean isSatisfiedBy(T entity);

    default Specification<T> and(Specification<T> other) {
        return entity -> this.isSatisfiedBy(entity) && other.isSatisfiedBy(entity);
    }

    default Specification<T> or(Specification<T> other) {
        return entity -> this.isSatisfiedBy(entity) || other.isSatisfiedBy(entity);
    }

    default Specification<T> not() {
        return entity -> !this.isSatisfiedBy(entity);
    }
}

