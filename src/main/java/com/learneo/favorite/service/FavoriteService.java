package com.learneo.favorite.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.favorite.dto.FavoriteSkillResponse;
import com.learneo.favorite.dto.FavoriteTeacherResponse;
import com.learneo.favorite.entity.FavoriteSkill;
import com.learneo.favorite.entity.FavoriteTeacher;
import com.learneo.favorite.repository.FavoriteSkillRepository;
import com.learneo.favorite.repository.FavoriteTeacherRepository;
import com.learneo.skill.entity.Skill;
import com.learneo.skill.repository.SkillRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteTeacherRepository teacherRepo;
    private final FavoriteSkillRepository skillRepo;
    private final UserService userService;
    private final SkillRepository skillRepository;
    private final JdbcTemplate jdbcTemplate;

    public FavoriteService(FavoriteTeacherRepository teacherRepo,
                           FavoriteSkillRepository skillRepo,
                           UserService userService,
                           SkillRepository skillRepository,
                           JdbcTemplate jdbcTemplate) {
        this.teacherRepo = teacherRepo;
        this.skillRepo = skillRepo;
        this.userService = userService;
        this.skillRepository = skillRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== Teacher Favorites ====================

    @Transactional
    public FavoriteTeacherResponse addFavoriteTeacher(Long currentUserId, Long teacherId) {
        if (currentUserId.equals(teacherId)) {
            throw new BadRequestException("You cannot favorite yourself");
        }

        User teacher = userService.findEntityById(teacherId);

        // Validate teacher has at least one active TEACH entry
        Integer teachCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_skills WHERE user_id = ? AND role_type = 'TEACH' AND is_active = TRUE",
                Integer.class, teacherId);
        if (teachCount == null || teachCount == 0) {
            throw new BadRequestException("User is not a teacher");
        }

        if (teacherRepo.findByUserIdAndTeacherId(currentUserId, teacherId).isPresent()) {
            throw new BadRequestException("Teacher already in favorites");
        }

        FavoriteTeacher ft = new FavoriteTeacher();
        ft.setUserId(currentUserId);
        ft.setTeacherId(teacherId);

        try {
            Long id = teacherRepo.insert(ft);
            ft.setId(id);
        } catch (DuplicateKeyException e) {
            throw new BadRequestException("Teacher already in favorites");
        }

        return toTeacherResponse(ft, teacher);
    }

    public List<FavoriteTeacherResponse> getFavoriteTeachers(Long currentUserId) {
        List<FavoriteTeacher> rows = teacherRepo.findByUserId(currentUserId);
        List<FavoriteTeacherResponse> out = new ArrayList<>();
        for (FavoriteTeacher ft : rows) {
            User teacher = userService.findEntityById(ft.getTeacherId());
            out.add(toTeacherResponse(ft, teacher));
        }
        return out;
    }

    @Transactional
    public void removeFavoriteTeacher(Long currentUserId, Long teacherId) {
        boolean deleted = teacherRepo.delete(currentUserId, teacherId);
        if (!deleted) {
            throw new ResourceNotFoundException("Favorite teacher not found");
        }
    }

    // ==================== Skill Favorites ====================

    @Transactional
    public FavoriteSkillResponse addFavoriteSkill(Long currentUserId, Long skillId) {
        Skill skill = skillRepository.findSkillById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        if (skillRepo.findByUserIdAndSkillId(currentUserId, skillId).isPresent()) {
            throw new BadRequestException("Skill already in favorites");
        }

        FavoriteSkill fs = new FavoriteSkill();
        fs.setUserId(currentUserId);
        fs.setSkillId(skillId);

        try {
            Long id = skillRepo.insert(fs);
            fs.setId(id);
        } catch (DuplicateKeyException e) {
            throw new BadRequestException("Skill already in favorites");
        }

        return toSkillResponse(fs, skill);
    }

    public List<FavoriteSkillResponse> getFavoriteSkills(Long currentUserId) {
        List<FavoriteSkill> rows = skillRepo.findByUserId(currentUserId);
        List<FavoriteSkillResponse> out = new ArrayList<>();
        for (FavoriteSkill fs : rows) {
            Skill skill = skillRepository.findSkillById(fs.getSkillId())
                    .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
            out.add(toSkillResponse(fs, skill));
        }
        return out;
    }

    @Transactional
    public void removeFavoriteSkill(Long currentUserId, Long skillId) {
        boolean deleted = skillRepo.delete(currentUserId, skillId);
        if (!deleted) {
            throw new ResourceNotFoundException("Favorite skill not found");
        }
    }

    // ==================== Helpers ====================

    private FavoriteTeacherResponse toTeacherResponse(FavoriteTeacher ft, User teacher) {
        FavoriteTeacherResponse res = new FavoriteTeacherResponse();
        res.setId(ft.getId());
        res.setTeacherId(ft.getTeacherId());
        res.setTeacherName(teacher.getName());
        res.setTeacherProfilePhoto(teacher.getProfilePhoto());
        res.setFavoritedAt(ft.getCreatedAt());
        return res;
    }

    private FavoriteSkillResponse toSkillResponse(FavoriteSkill fs, Skill skill) {
        FavoriteSkillResponse res = new FavoriteSkillResponse();
        res.setId(fs.getId());
        res.setSkillId(fs.getSkillId());
        res.setSkillName(skill.getName());
        res.setCategory(skill.getCategory());
        res.setFavoritedAt(fs.getCreatedAt());
        return res;
    }
}