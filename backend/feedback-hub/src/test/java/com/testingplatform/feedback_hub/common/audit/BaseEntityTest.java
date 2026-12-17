package com.testingplatform.feedback_hub.common.audit;

import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BaseEntity Unit Tests")
class BaseEntityTest {

    // Concrete subclass for testing abstract BaseEntity
    @SuperBuilder
    @NoArgsConstructor
    private static class TestEntity extends BaseEntity {
    }

    @Test
    @DisplayName("generatePublicId should set a valid UUID when null")
    void generatePublicIdShouldSetUuidWhenNull() {
        TestEntity entity = new TestEntity();
        assertThat(entity.getPublicId()).isNull();

        entity.generatePublicId();

        assertThat(entity.getPublicId()).isNotBlank();
        assertThat(UUID.fromString(entity.getPublicId())).isNotNull();
    }

    @Test
    @DisplayName("generatePublicId should not overwrite existing publicId")
    void generatePublicIdShouldNotOverwriteExisting() {
        TestEntity entity = new TestEntity();
        String existing = "existing-public-id";
        entity.setPublicId(existing);

        entity.generatePublicId();

        assertThat(entity.getPublicId()).isEqualTo(existing);
    }

    @Test
    @DisplayName("builder should populate fields via SuperBuilder")
    void builderShouldPopulateFields() {
        LocalDateTime now = LocalDateTime.now();

        TestEntity entity = (TestEntity) TestEntity.builder()
                .publicId("pid-123")
                .createdAt(now)
                .createdBy("tester")
                .updatedAt(now)
                .updatedBy("updater")
                .build();

        assertThat(entity.getPublicId()).isEqualTo("pid-123");
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getCreatedBy()).isEqualTo("tester");
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedBy()).isEqualTo("updater");
    }

    @Test
    @DisplayName("getters and setters should work")
    void gettersAndSettersShouldWork() {
        TestEntity entity = new TestEntity();
        LocalDateTime now = LocalDateTime.now();

        entity.setId(1L);
        entity.setPublicId("pid");
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setCreatedBy("creator");
        entity.setUpdatedBy("modifier");

        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getPublicId()).isEqualTo("pid");
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
        assertThat(entity.getCreatedBy()).isEqualTo("creator");
        assertThat(entity.getUpdatedBy()).isEqualTo("modifier");
    }

    @Test
    @DisplayName("all-args constructor should set all fields")
    void allArgsConstructorShouldSetFields() {
        LocalDateTime now = LocalDateTime.now();

        TestEntity entity = new TestEntity();
        entity.setId(5L);
        entity.setPublicId("pid-5");
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setCreatedBy("c");
        entity.setUpdatedBy("u");

        assertThat(entity.getId()).isEqualTo(5L);
        assertThat(entity.getPublicId()).isEqualTo("pid-5");
    }
}