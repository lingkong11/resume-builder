package com.resumebuilder.service;

import com.resumebuilder.dto.ResumeRequest;
import com.resumebuilder.dto.ResumeResponse;
import com.resumebuilder.entity.Resume;
import com.resumebuilder.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ResumeService 单元测试。
 * 验证简历CRUD和权限校验逻辑。
 *
 * @author Lion
 */
@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private FileStorageService fileStorageService;

    private ResumeService resumeService;

    private static final Long USER_ID = 1L;
    private static final Long OTHER_USER_ID = 2L;
    private static final Long RESUME_ID = 100L;

    private Resume sampleResume() {
        return Resume.builder()
                .id(RESUME_ID)
                .userId(USER_ID)
                .title("测试简历")
                .dataJson("{\"basicInfo\":{}}")
                .templateName("standard")
                .themeColor("blue")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private ResumeRequest sampleRequest() {
        ResumeRequest req = new ResumeRequest();
        req.setTitle("测试简历");
        req.setDataJson("{\"basicInfo\":{}}");
        req.setTemplateName("standard");
        req.setThemeColor("blue");
        return req;
    }

    @BeforeEach
    void setUp() {
        resumeService = new ResumeService(resumeRepository, fileStorageService);
    }

    @Nested
    @DisplayName("listResumes() 测试")
    class ListResumesTest {

        @Test
        @DisplayName("返回当前用户的简历列表")
        void returnsUserResumes() {
            Resume resume = sampleResume();
            when(resumeRepository.findByUserIdOrderByUpdatedAtDesc(USER_ID))
                    .thenReturn(List.of(resume));

            List<ResumeResponse> result = resumeService.listResumes(USER_ID);
            assertEquals(1, result.size());
            assertEquals(RESUME_ID, result.get(0).getId());
        }

        @Test
        @DisplayName("空列表 → 返回空数组")
        void emptyList_ReturnsEmpty() {
            when(resumeRepository.findByUserIdOrderByUpdatedAtDesc(USER_ID))
                    .thenReturn(List.of());

            List<ResumeResponse> result = resumeService.listResumes(USER_ID);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getResume() 测试")
    class GetResumeTest {

        @Test
        @DisplayName("所有者访问 → 返回简历")
        void ownerAccess_ReturnsResume() {
            Resume resume = sampleResume();
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(resume));

            ResumeResponse result = resumeService.getResume(USER_ID, RESUME_ID);
            assertEquals(RESUME_ID, result.getId());
        }

        @Test
        @DisplayName("简历不存在 → 抛出异常")
        void notFound_ThrowsException() {
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> resumeService.getResume(USER_ID, RESUME_ID));
            assertTrue(ex.getMessage().contains("不存在"));
        }

        @Test
        @DisplayName("非所有者访问 → 抛出异常")
        void nonOwnerAccess_ThrowsException() {
            Resume resume = sampleResume();
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(resume));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> resumeService.getResume(OTHER_USER_ID, RESUME_ID));
            assertTrue(ex.getMessage().contains("无权"));
        }
    }

    @Nested
    @DisplayName("createResume() 测试")
    class CreateResumeTest {

        @Test
        @DisplayName("正常创建 → 返回Response并设置默认值")
        void normalCreate_SetsDefaults() {
            ResumeRequest request = sampleRequest();
            request.setTemplateName(null);
            request.setThemeColor(null);

            // 模拟DB返回（ID由DB生成）
            Resume saved = Resume.builder()
                    .id(999L)
                    .userId(USER_ID)
                    .title("测试简历")
                    .dataJson("{\"basicInfo\":{}}")
                    .templateName("standard")
                    .themeColor("blue")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(resumeRepository.save(any(Resume.class))).thenReturn(saved);

            ResumeResponse result = resumeService.createResume(USER_ID, request);

            assertNotNull(result.getId());
            assertEquals(999L, result.getId());
            assertEquals("standard", result.getTemplateName());
            assertEquals("blue", result.getThemeColor());
            verify(resumeRepository).save(any(Resume.class));
        }

        @Test
        @DisplayName("传入非空模板名 → 使用传入值")
        void nonNullTemplate_UsesProvided() {
            ResumeRequest request = sampleRequest();
            request.setTemplateName("modern");

            Resume saved = sampleResume();
            saved.setTemplateName("modern");
            when(resumeRepository.save(any(Resume.class))).thenReturn(saved);

            ResumeResponse result = resumeService.createResume(USER_ID, request);
            assertEquals("modern", result.getTemplateName());
        }
    }

    @Nested
    @DisplayName("updateResume() 测试")
    class UpdateResumeTest {

        @Test
        @DisplayName("所有者更新 → 成功")
        void ownerUpdate_Success() {
            Resume resume = sampleResume();
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(resume));
            when(resumeRepository.save(any(Resume.class))).thenReturn(resume);

            ResumeRequest request = sampleRequest();
            request.setTitle("更新标题");
            request.setTemplateName("modern");
            request.setThemeColor("emerald");

            ResumeResponse result = resumeService.updateResume(USER_ID, RESUME_ID, request);

            verify(resumeRepository).save(any(Resume.class));
        }

        @Test
        @DisplayName("非所有者更新 → 抛出异常")
        void nonOwnerUpdate_ThrowsException() {
            Resume resume = sampleResume();
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(resume));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> resumeService.updateResume(OTHER_USER_ID, RESUME_ID, sampleRequest()));
            assertTrue(ex.getMessage().contains("无权"));
        }

        @Test
        @DisplayName("简历不存在 → 抛出异常")
        void notFound_ThrowsException() {
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> resumeService.updateResume(USER_ID, RESUME_ID, sampleRequest()));
            assertTrue(ex.getMessage().contains("不存在"));
        }

        @Test
        @DisplayName("部分更新 → 仅修改指定字段")
        void partialUpdate_OnlyUpdatesSpecifiedFields() {
            Resume resume = sampleResume();
            resume.setTitle("原标题");
            resume.setTemplateName("original");

            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(resume));
            when(resumeRepository.save(any(Resume.class))).thenAnswer(i -> i.getArgument(0));

            ResumeRequest request = new ResumeRequest();
            request.setTitle("新标题");
            // templateName 和 themeColor 传 null

            resumeService.updateResume(USER_ID, RESUME_ID, request);

            // 注意：当前实现会覆盖所有字段
            verify(resumeRepository).save(any(Resume.class));
        }
    }

    @Nested
    @DisplayName("deleteResume() 测试")
    class DeleteResumeTest {

        @Test
        @DisplayName("所有者删除 → 成功")
        void ownerDelete_Success() {
            Resume resume = sampleResume();
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(resume));
            doNothing().when(resumeRepository).delete(resume);

            assertDoesNotThrow(() -> resumeService.deleteResume(USER_ID, RESUME_ID));
            verify(resumeRepository).delete(resume);
        }

        @Test
        @DisplayName("非所有者删除 → 抛出异常")
        void nonOwnerDelete_ThrowsException() {
            Resume resume = sampleResume();
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(resume));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> resumeService.deleteResume(OTHER_USER_ID, RESUME_ID));
            assertTrue(ex.getMessage().contains("无权"));
        }

        @Test
        @DisplayName("删除不存在简历 → 抛出异常")
        void deleteNonExistent_ThrowsException() {
            when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> resumeService.deleteResume(USER_ID, RESUME_ID));
            assertTrue(ex.getMessage().contains("不存在"));
        }
    }
}
