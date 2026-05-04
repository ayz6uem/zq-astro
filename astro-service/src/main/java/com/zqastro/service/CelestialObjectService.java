package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.zqastro.common.enums.ObjectType;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.CelestialObjectMapper;
import com.zqastro.entity.CelestialObject;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CelestialObjectService {

    private final CelestialObjectMapper celestialObjectMapper;

    private Cache<String, List<CelestialObject>> searchCache;
    private Cache<String, CelestialObject> objectCache;

    @PostConstruct
    public void init() {
        searchCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .build();

        objectCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(2, TimeUnit.HOURS)
                .build();
    }

    public List<CelestialObject> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }

        String cacheKey = "search:" + keyword.toLowerCase().trim();
        return searchCache.get(cacheKey, k -> {
            String searchTerm = "%" + keyword.trim() + "%";
            return celestialObjectMapper.selectList(
                    new LambdaQueryWrapper<CelestialObject>()
                            .or(w -> w
                                    .like(CelestialObject::getName, keyword.trim())
                                    .like(CelestialObject::getCommonName, keyword.trim())
                                    .like(CelestialObject::getCatalogId, keyword.trim())
                            )
                            .eq(CelestialObject::getDeleted, 0)
                            .orderByAsc(CelestialObject::getName)
                            .last("LIMIT 20")
            );
        });
    }

    public CelestialObject getByCatalogId(String catalogId) {
        if (catalogId == null || catalogId.trim().isEmpty()) {
            return null;
        }

        String cacheKey = "catalog:" + catalogId.trim().toUpperCase();
        return objectCache.get(cacheKey, k -> 
            celestialObjectMapper.selectOne(
                    new LambdaQueryWrapper<CelestialObject>()
                            .eq(CelestialObject::getCatalogId, catalogId.trim().toUpperCase())
                            .eq(CelestialObject::getDeleted, 0)
            )
        );
    }

    public CelestialObject getByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }

        String cacheKey = "name:" + name.trim().toLowerCase();
        return objectCache.get(cacheKey, k -> 
            celestialObjectMapper.selectOne(
                    new LambdaQueryWrapper<CelestialObject>()
                            .or(w -> w
                                    .eq(CelestialObject::getName, name.trim())
                                    .eq(CelestialObject::getCommonName, name.trim())
                            )
                            .eq(CelestialObject::getDeleted, 0)
            )
        );
    }

    public List<CelestialObject> getByType(ObjectType type) {
        return celestialObjectMapper.selectList(
                new LambdaQueryWrapper<CelestialObject>()
                        .eq(CelestialObject::getType, type)
                        .eq(CelestialObject::getDeleted, 0)
                        .orderByAsc(CelestialObject::getName)
        );
    }

    public void clearCache() {
        searchCache.invalidateAll();
        objectCache.invalidateAll();
    }
}
