package io.jay.tddspringbootorderinsideout.shipping.store;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.*;
import java.util.stream.Collectors;

public class FakeShippingJpaRepository implements ShippingJpaRepository {

    private final Map<String, ShippingAddressEntity> shippingMap;

    public FakeShippingJpaRepository() {
        shippingMap = new HashMap<>();
    }

    @Override
    public List<ShippingAddressEntity> findAll() {
        return new ArrayList<>(shippingMap.values());
    }

    @Override
    public List<ShippingAddressEntity> findAll(Sort sort) {
        return new ArrayList<>(shippingMap.values());
    }

    @Override
    public Page<ShippingAddressEntity> findAll(Pageable pageable) {
        List<ShippingAddressEntity> all = new ArrayList<>(shippingMap.values());
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), all.size());
        List<ShippingAddressEntity> subList = start < all.size() ? all.subList(start, end) : new ArrayList<>();
        return new PageImpl<>(subList, pageable, all.size());
    }

    @Override
    public List<ShippingAddressEntity> findAllById(Iterable<String> strings) {
        List<ShippingAddressEntity> result = new ArrayList<>();
        for (String id : strings) {
            if (shippingMap.containsKey(id)) {
                result.add(shippingMap.get(id));
            }
        }
        return result;
    }

    @Override
    public long count() {
        return shippingMap.size();
    }

    @Override
    public void deleteById(String s) {
        shippingMap.remove(s);
    }

    @Override
    public void delete(ShippingAddressEntity entity) {
        shippingMap.remove(entity.getId());
    }

    @Override
    public void deleteAllById(Iterable<? extends String> strings) {
        for (String id : strings) {
            shippingMap.remove(id);
        }
    }

    @Override
    public void deleteAll(Iterable<? extends ShippingAddressEntity> entities) {
        for (ShippingAddressEntity entity : entities) {
            shippingMap.remove(entity.getId());
        }
    }

    @Override
    public void deleteAll() {
        shippingMap.clear();
    }

    @Override
    public <S extends ShippingAddressEntity> S save(S entity) {
        shippingMap.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public <S extends ShippingAddressEntity> List<S> saveAll(Iterable<S> entities) {
        List<S> result = new ArrayList<>();
        for (S entity : entities) {
            shippingMap.put(entity.getId(), entity);
            result.add(entity);
        }
        return result;
    }

    @Override
    public Optional<ShippingAddressEntity> findById(String s) {
        return shippingMap.containsKey(s) ? Optional.of(shippingMap.get(s)) : Optional.empty();
    }

    @Override
    public boolean existsById(String s) {
        return shippingMap.containsKey(s);
    }

    @Override
    public void flush() {
        // No-op for fake implementation
    }

    @Override
    public <S extends ShippingAddressEntity> S saveAndFlush(S entity) {
        return save(entity);
    }

    @Override
    public <S extends ShippingAddressEntity> List<S> saveAllAndFlush(Iterable<S> entities) {
        return saveAll(entities);
    }

    @Override
    public void deleteAllInBatch(Iterable<ShippingAddressEntity> entities) {
        deleteAll(entities);
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<String> strings) {
        deleteAllById(strings);
    }

    @Override
    public void deleteAllInBatch() {
        deleteAll();
    }

    @Override
    public ShippingAddressEntity getOne(String s) {
        return shippingMap.get(s);
    }

    @Override
    public ShippingAddressEntity getById(String s) {
        return shippingMap.get(s);
    }

    @Override
    public <S extends ShippingAddressEntity> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends ShippingAddressEntity> List<S> findAll(Example<S> example) {
        return new ArrayList<>();
    }

    @Override
    public <S extends ShippingAddressEntity> List<S> findAll(Example<S> example, Sort sort) {
        return new ArrayList<>();
    }

    @Override
    public <S extends ShippingAddressEntity> Page<S> findAll(Example<S> example, Pageable pageable) {
        return new PageImpl<>(Collections.emptyList(), pageable, 0);
    }

    @Override
    public <S extends ShippingAddressEntity> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends ShippingAddressEntity> boolean exists(Example<S> example) {
        return false;
    }

    // Helper class for Page implementation
    private static class PageImpl<T> implements Page<T> {
        private final List<T> content;
        private final Pageable pageable;
        private final long total;

        public PageImpl(List<T> content, Pageable pageable, long total) {
            this.content = content;
            this.pageable = pageable;
            this.total = total;
        }

        @Override
        public int getTotalPages() {
            return (int) Math.ceil((double) total / pageable.getPageSize());
        }

        @Override
        public long getTotalElements() {
            return total;
        }

        @Override
        public int getNumber() {
            return pageable.getPageNumber();
        }

        @Override
        public int getSize() {
            return pageable.getPageSize();
        }

        @Override
        public int getNumberOfElements() {
            return content.size();
        }

        @Override
        public List<T> getContent() {
            return content;
        }

        @Override
        public boolean hasContent() {
            return !content.isEmpty();
        }

        @Override
        public boolean isFirst() {
            return pageable.getPageNumber() == 0;
        }

        @Override
        public boolean isLast() {
            return getNumber() >= getTotalPages() - 1;
        }

        @Override
        public boolean hasNext() {
            return !isLast();
        }

        @Override
        public boolean hasPrevious() {
            return !isFirst();
        }

        @Override
        public Pageable nextPageable() {
            return null;
        }

        @Override
        public Pageable previousPageable() {
            return null;
        }

        @Override
        public <S> Page<S> map(java.util.function.Function<? super T, ? extends S> converter) {
            return new PageImpl<>(content.stream().map(converter).collect(Collectors.toList()), pageable, total);
        }

        @Override
        public java.util.Iterator<T> iterator() {
            return content.iterator();
        }

        @Override
        public Sort getSort() {
            return pageable.getSort();
        }
    }
}