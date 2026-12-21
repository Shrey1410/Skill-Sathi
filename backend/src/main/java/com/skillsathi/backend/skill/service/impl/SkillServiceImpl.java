package com.skillsathi.backend.skill.service.impl;

import com.skillsathi.backend.utility.config.AsyncConfig;
import java.util.Locale;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillsathi.backend.auth.entity.User;
import com.skillsathi.backend.auth.repository.UserRepository;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillCategory;
import com.skillsathi.backend.skill.constants.EnumConstants.ProficiencyLevel;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillSuggestionStatus;
import com.skillsathi.backend.skill.constants.EnumConstants.UserSkillWishStatus;
import com.skillsathi.backend.skill.constants.MessageConstants;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSetRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.MoveWishToSkillCardRequestDTO;
import com.skillsathi.backend.skill.entity.Skill;
import com.skillsathi.backend.skill.entity.SkillSuggestion;
import com.skillsathi.backend.skill.entity.UserSkill;
import com.skillsathi.backend.skill.entity.UserSkillWish;
import com.skillsathi.backend.skill.exception.SkillException;
import com.skillsathi.backend.skill.repository.SkillSetRepository;
import com.skillsathi.backend.skill.repository.SkillSuggestionRepository;
import com.skillsathi.backend.skill.repository.UserSkillRepository;
import com.skillsathi.backend.skill.repository.UserSkillWishRepository;
import com.skillsathi.backend.skill.service.SkillService;

@Service
@Transactional
public class SkillServiceImpl implements SkillService {

    private final SkillSuggestionRepository skillSuggestionRepository;
    private final SkillSetRepository skillSetRepository;
    private final UserRepository userRepository;
    private final UserSkillWishRepository userSkillWishRepository;
    private final UserSkillRepository userSkillRepository;
    private final ModelMapper modelMapper = new ModelMapper();

    public SkillServiceImpl(SkillSuggestionRepository skillSuggestionRepository,
            SkillSetRepository skillSetRepository, UserRepository userRepository,
            UserSkillWishRepository userSkillWishRepository, UserSkillRepository userSkillRepository,
            AsyncConfig asyncConfig) {
        this.skillSuggestionRepository = skillSuggestionRepository;
        this.skillSetRepository = skillSetRepository;
        this.userRepository = userRepository;
        this.userSkillWishRepository = userSkillWishRepository;
        this.userSkillRepository = userSkillRepository;
    }

    /**
     * Returns all statuses of a user's wishes, with optional text/category filters
     * and explicit paging.
     */
    @Override
    public Page<UserSkillWishDTO> getUserWishList(Integer userId, String query, String category, int pageNo,
            int pageSize)
            throws SkillException {
        try {
            // Verify userId
            requireUserId(userId);

            // Validate the Optional parameter category and query
            SkillCategory normalizedCategory = parseEnum(category, SkillCategory.class,
                    MessageConstants.INVALID_SKILL_CATEGORY);

            String cleanQuery = clean(query);

            // Create a Page request
            Pageable pageable = PageRequest.of(pageNo, pageSize);

            return userSkillWishRepository.getUserWishList(userId, cleanQuery, normalizedCategory, pageable)
                    .map(entry -> modelMapper.map(entry, UserSkillWishDTO.class));
        } catch (Exception e) {
            throw new SkillException(e.getMessage());
        }
    }

    /**
     * Returns only the authenticated user's skill-card entries, filtered and paged.
     */
    @Override
    public Page<UserSkillDTO> getUserSkillCard(Integer userId, String query, String category, int pageNo,
            int pageSize) throws SkillException {
        try {
            if (userId == null) {
                throw new SkillException("Invalid user ID.");
            }

            // Convert the Category into a Valid Category
            SkillCategory normalizedCategory = parseEnum(category, SkillCategory.class,
                    MessageConstants.INVALID_SKILL_CATEGORY);

            // Create a Page request
            Pageable pageable = PageRequest.of(pageNo, pageSize);

            String cleanQuery = clean(query);

            return userSkillRepository.findUserSkillCard(userId, cleanQuery, normalizedCategory, pageable)
                    .map(entry -> modelMapper.map(entry, UserSkillDTO.class));
        } catch (Exception e) {
            throw new SkillException(e.getMessage());
        }
    }

    /**
     * Searches the shared catalog; blank filters are ignored and invalid categories
     * are rejected.
     */
    @Override
    public Page<SkillDTO> getSkillSet(String query, String category, int pageNo, int pageSize) {
        try {
            SkillCategory normalizedCategory = parseEnum(category, SkillCategory.class,
                    MessageConstants.INVALID_SKILL_CATEGORY);
            // Create a Page request
            Pageable pageable = PageRequest.of(pageNo, pageSize);

            String cleanQuery = clean(query);
            return skillSetRepository.search(cleanQuery, normalizedCategory, pageable)
                    .map(skill -> modelMapper.map(skill, SkillDTO.class));
        } catch (Exception e) {
            throw new SkillException(e.getMessage());
        }
    }

    /**
     * Creates or updates one card entry. The caller must own an updated entry;
     * duplicate user/skill pairs are rejected and proficiency can only rise.
     * When a matching wish exists, its status is recalculated after persistence
     * using the new card proficiency. All writes participate in this service's
     * transaction so the card and related wish statuses stay consistent.
     */
    @Override
    public UserSkillDTO addOrUpdateSkillToSkillCard(UserSkillRequestDTO request, Integer userId) {
        requireUserId(userId);
        if (request == null || request.getSkillId() == null) {
            throw new SkillException("Invalid skill ID.");
        }
        if (request.getProficiencyLevel() == null) {
            throw new SkillException("Proficiency level is required.");
        }
        if (request.getYearsOfExp() != null && request.getYearsOfExp() < 0) {
            throw new SkillException("Years of experience cannot be negative.");
        }

        User user = findUser(userId);
        Skill skill = findSkill(request.getSkillId());
        UserSkill entry;

        if (request.getId() == null) {
            if (userSkillRepository.existsByUser_IdAndSkill_Id(userId, skill.getId())) {
                throw new SkillException("This skill is already on the user's skill card.");
            }
            entry = new UserSkill();
            entry.setUser(user);
            entry.setSkill(skill);
            entry.setProficiencyLevel(request.getProficiencyLevel());
            entry.setYearsOfExp(request.getYearsOfExp());
        } else {
            entry = userSkillRepository.findById(request.getId())
                    .orElseThrow(() -> new SkillException("User skill entry not found."));
            if (!entry.getUser().getId().equals(userId)) {
                throw new SkillException("User skill entry does not belong to the authenticated user.");
            }
            if (!entry.getSkill().getId().equals(skill.getId())
                    && userSkillRepository.existsByUser_IdAndSkill_IdAndIdNot(userId, skill.getId(), entry.getId())) {
                throw new SkillException("This skill is already on the user's skill card.");
            }
            if (entry.getProficiencyLevel() == null) {
                throw new SkillException("Existing skill entry has no proficiency level.");
            }
            if (request.getProficiencyLevel().ordinal() < entry.getProficiencyLevel().ordinal()) {
                throw new SkillException("Proficiency level can only be increased.");
            }
            Integer previousSkillId = entry.getSkill().getId();
            entry.setSkill(skill);
            entry.setProficiencyLevel(request.getProficiencyLevel());
            entry.setYearsOfExp(request.getYearsOfExp());
            UserSkill saved = userSkillRepository.save(entry);
            if (!previousSkillId.equals(skill.getId())) {
                synchronizeWishStatus(userId, previousSkillId, null);
            }
            synchronizeWishStatus(userId, skill.getId(), request.getProficiencyLevel());
            return modelMapper.map(saved, UserSkillDTO.class);
        }

        UserSkill saved = userSkillRepository.save(entry);
        synchronizeWishStatus(userId, skill.getId(), request.getProficiencyLevel());
        return modelMapper.map(saved, UserSkillDTO.class);
    }

    /**
     * Creates or updates a wish identified by its ID, user, skill, and target
     * proficiency. Multiple targets for one skill are allowed, but duplicate
     * targets are rejected. If a card entry exists, its level determines whether
     * this wish is WISH or ACHIEVED.
     */
    @Override
    public UserSkillWishDTO addOrUpdateSkillToWishList(UserSkillWishRequestDTO request, Integer userId) {
        requireUserId(userId);
        if (request == null || request.getSkillId() == null || request.getTargetProficiencyLevel() == null) {
            throw new SkillException("Skill ID and target proficiency level are required.");
        }

        User user = findUser(userId);
        Skill skill = findSkill(request.getSkillId());
        UserSkill cardEntry = userSkillRepository.findByUser_IdAndSkill_Id(userId, skill.getId()).orElse(null);
        UserSkillWish entry;
        if (request.getId() == null) {
            if (userSkillWishRepository.existsByUser_IdAndSkill_IdAndTargetProficiencyLevel(
                    userId, skill.getId(), request.getTargetProficiencyLevel())) {
                throw new SkillException("A wish for this skill and proficiency level already exists.");
            }
            entry = new UserSkillWish();
            entry.setUser(user);
            entry.setSkill(skill);
        } else {
            entry = userSkillWishRepository.findById(request.getId())
                    .orElseThrow(() -> new SkillException("Wish-list entry not found."));
            if (!entry.getUser().getId().equals(userId)) {
                throw new SkillException("Wish-list entry does not belong to the authenticated user.");
            }
            if (userSkillWishRepository.existsByUser_IdAndSkill_IdAndTargetProficiencyLevelAndIdNot(
                    userId, skill.getId(), request.getTargetProficiencyLevel(), entry.getId())) {
                throw new SkillException("A wish for this skill and proficiency level already exists.");
            }
            entry.setSkill(skill);
        }
        entry.setTargetProficiencyLevel(request.getTargetProficiencyLevel());
        entry.setStatus(cardEntry != null && cardEntry.getProficiencyLevel() != null
                && cardEntry.getProficiencyLevel().ordinal() >= request.getTargetProficiencyLevel().ordinal()
                        ? UserSkillWishStatus.ACHIEVED
                        : UserSkillWishStatus.WISH);
        return modelMapper.map(userSkillWishRepository.save(entry), UserSkillWishDTO.class);
    }

    /**
     * Converts an active wish into a card skill. If the user already has that
     * skill on the card, this updates the existing entry instead of inserting a
     * duplicate. The requested proficiency cannot lower the current level;
     * omitted years of experience preserve the existing value. After saving,
     * every wish for that skill is independently marked WISH or ACHIEVED.
     */
    @Override
    public UserSkillDTO moveWishToSkillCard(MoveWishToSkillCardRequestDTO request, Integer userId) {
        requireUserId(userId);
        if (request == null || request.getWishId() == null || request.getProficiencyLevel() == null) {
            throw new SkillException("Wish ID and proficiency level are required.");
        }
        if (request.getYearsOfExp() != null && request.getYearsOfExp() < 0) {
            throw new SkillException("Years of experience cannot be negative.");
        }
        UserSkillWish wish = userSkillWishRepository.findById(request.getWishId())
                .orElseThrow(() -> new SkillException("Wish-list entry not found."));
        if (!wish.getUser().getId().equals(userId)) {
            throw new SkillException("Wish-list entry does not belong to the authenticated user.");
        }
        if (wish.getStatus() != UserSkillWishStatus.WISH) {
            throw new SkillException("Only active wishes can be moved to the skill card.");
        }
        UserSkill entry = userSkillRepository
                .findByUser_IdAndSkill_Id(userId, wish.getSkill().getId()).orElse(null);
        boolean create = entry == null;
        if (create) {
            entry = new UserSkill();
            entry.setUser(wish.getUser());
            entry.setSkill(wish.getSkill());
        } else if (entry.getProficiencyLevel() == null) {
            throw new SkillException("Existing skill entry has no proficiency level.");
        } else if (request.getProficiencyLevel().ordinal() < entry.getProficiencyLevel().ordinal()) {
            throw new SkillException("Proficiency level can only be increased.");
        }
        entry.setProficiencyLevel(request.getProficiencyLevel());
        if (request.getYearsOfExp() != null || create) {
            entry.setYearsOfExp(request.getYearsOfExp());
        }
        UserSkill saved = userSkillRepository.save(entry);
        synchronizeWishStatus(userId, wish.getSkill().getId(), request.getProficiencyLevel());
        return modelMapper.map(saved, UserSkillDTO.class);
    }

    /**
     * Re-evaluates every target level for this user/skill pair after card changes.
     */
    private void synchronizeWishStatus(Integer userId, Integer skillId,
            ProficiencyLevel cardLevel) {
        userSkillWishRepository.findAllByUser_IdAndSkill_Id(userId, skillId).forEach(wish -> {
            UserSkillWishStatus status = cardLevel != null && wish.getTargetProficiencyLevel() != null
                    && cardLevel.ordinal() >= wish.getTargetProficiencyLevel().ordinal()
                            ? UserSkillWishStatus.ACHIEVED
                            : UserSkillWishStatus.WISH;
            if (wish.getStatus() != status) {
                wish.setStatus(status);
                userSkillWishRepository.save(wish);
            }
        });
    }

    /**
     * Creates or edits a catalog record. Updates require an existing ID; names
     * are trimmed and must be unique case-insensitively within their category.
     */
    @Override
    public SkillDTO addOrUpdateSkillToSkillSet(SkillSetRequestDTO dto) {
        if (dto == null) {
            throw new SkillException("Skill details are required.");
        }
        String name = normalizeRequired(dto.getSkillName(), "Skill name");
        String description = normalizeRequired(dto.getDescription(), "Skill description");
        if (dto.getSkillCategory() == null) {
            throw new SkillException("Skill category is required.");
        }
        boolean duplicate = dto.getId() == null
                ? skillSetRepository.existsBySkillNameIgnoreCaseAndSkillCategory(name, dto.getSkillCategory())
                : skillSetRepository.existsBySkillNameIgnoreCaseAndSkillCategoryAndIdNot(
                        name, dto.getSkillCategory(), dto.getId());
        if (duplicate) {
            throw new SkillException("A skill with this name and category already exists.");
        }
        Skill skill = dto.getId() == null ? new Skill()
                : skillSetRepository.findById(dto.getId())
                        .orElseThrow(() -> new SkillException("Skill not found in the catalog."));
        skill.setSkillName(name);
        skill.setSkillCategory(dto.getSkillCategory());
        skill.setDescription(description);
        return modelMapper.map(skillSetRepository.save(skill), SkillDTO.class);
    }

    /**
     * Saves a pending suggestion under the authenticated user after normalizing its
     * text.
     */
    @Override
    public String suggestSkill(SkillSuggestionRequestDTO dto, Integer userId) {
        requireUserId(userId);
        if (dto == null || dto.getSkillCategory() == null) {
            throw new SkillException("Skill suggestion details are required.");
        }
        SkillSuggestion suggestion = new SkillSuggestion();
        suggestion.setSuggestedBy(findUser(userId));
        suggestion.setSkillName(normalizeRequired(dto.getSkillName(), "Skill name"));
        suggestion.setSkillCategory(dto.getSkillCategory());
        suggestion.setDescription(normalizeRequired(dto.getDescription(), "Skill description"));
        suggestion.setStatus(SkillSuggestionStatus.PENDING);
        skillSuggestionRepository.save(suggestion);
        return "Skill suggestion submitted for review.";
    }

    /**
     * Lists all or status-filtered suggestions using the caller-supplied page
     * bounds.
     */
    @Override
    public Page<SkillSuggestionDTO> getSkillSuggestions(String status, int pageNo, int pageSize) {
        SkillSuggestionStatus parsedStatus = parseEnum(status, SkillSuggestionStatus.class,
                MessageConstants.INVALID_SUGGESTION_STATUS);
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        Page<SkillSuggestion> suggestions = parsedStatus == null
                ? skillSuggestionRepository.findAll(pageable)
                : skillSuggestionRepository.findByStatus(parsedStatus, pageable);
        return suggestions.map(suggestion -> modelMapper.map(suggestion, SkillSuggestionDTO.class));
    }

    /**
     * Reviews a pending suggestion once. Approval creates the catalog entry in
     * the same transaction; pending cannot be used as a final review status.
     */
    @Override
    public SkillSuggestionDTO updateSkillSuggestionStatus(Integer suggestionId, SkillSuggestionStatus status) {
        if (suggestionId == null || status == SkillSuggestionStatus.PENDING) {
            throw new SkillException(MessageConstants.SUGGESTION_FINAL_STATUS_REQUIRED);
        }
        SkillSuggestion suggestion = skillSuggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new SkillException("Skill suggestion not found."));
        if (suggestion.getStatus() != SkillSuggestionStatus.PENDING) {
            throw new SkillException("Only pending skill suggestions can be reviewed.");
        }
        suggestion.setStatus(status);
        if (status == SkillSuggestionStatus.APPROVED) {
            // Approval adds the proposed skill to the shared catalog in the same
            // transaction.
            Skill skill = new Skill();
            skill.setSkillName(suggestion.getSkillName());
            skill.setSkillCategory(suggestion.getSkillCategory());
            skill.setDescription(suggestion.getDescription());
            skillSetRepository.save(skill);
        }
        return modelMapper.map(skillSuggestionRepository.save(suggestion), SkillSuggestionDTO.class);
    }

    /**
     * Resolves the authenticated user or raises a domain error when the account is
     * missing.
     */
    private User findUser(Integer userId) {
        return userRepository.findById(userId).orElseThrow(() -> new SkillException("User not found."));
    }

    /** Resolves a catalog skill or raises a domain error when it does not exist. */
    private Skill findSkill(Integer skillId) {
        return skillSetRepository.findById(skillId)
                .orElseThrow(() -> new SkillException("Skill not found in the catalog."));
    }

    /** Trims required text and checks the same length limits as the request DTO. */
    private String normalizeRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new SkillException(fieldName + " is required.");
        }
        String normalized = value.trim();
        if (normalized.length() < 2 || normalized.length() > (fieldName.equals("Skill description") ? 1000 : 100)) {
            throw new SkillException(fieldName + " has an invalid length.");
        }
        return normalized;
    }

    /**
     * Converts blank optional filters to null so repository queries omit that
     * filter.
     */
    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /**
     * Rejects missing authenticated user IDs before user-scoped repository
     * operations.
     */
    private void requireUserId(Integer userId) throws SkillException {
        if (userId == null) {
            throw new SkillException("Invalid user ID.");
        }
    }

    /** Parses optional enum filters case-insensitively; blank means no filter. */
    private <E extends Enum<E>> E parseEnum(String value, Class<E> enumType, String message) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new SkillException(message);
        }
    }
}
