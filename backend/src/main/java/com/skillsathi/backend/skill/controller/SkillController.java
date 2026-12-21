package com.skillsathi.backend.skill.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import com.skillsathi.backend.auth.exception.AuthException;
import com.skillsathi.backend.skill.constants.MessageConstants;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSetRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionStatusRequest;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishRequestDTO;
import com.skillsathi.backend.skill.exception.SkillException;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.MoveWishToSkillCardRequestDTO;
import com.skillsathi.backend.skill.service.SkillService;
import com.skillsathi.backend.utility.service.JWTService;

@RestController
@RequestMapping("/api/v1/skill")
@Validated
public class SkillController {

    private final SkillService skillService;

    SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    /**
     * Returns the authenticated user's WISH and ACHIEVED targets. Blank query and
     * category filters are optional; page number and size are validated before
     * being passed to the service.
     *
     * @param jwt authenticated principal; its user ID scopes the results
     * @return matching wish entries, including each target's current status
     */
    @GetMapping("/wish-list")
    public ResponseEntity<Page<UserSkillWishDTO>> getUserWishList(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam @NotNull(message = MessageConstants.REQUIRED) @Min(value = 0, message = MessageConstants.PAGE_NUMBER_MIN) Integer pageNo,
            @RequestParam @NotNull(message = MessageConstants.REQUIRED) @Min(value = 5, message = MessageConstants.PAGE_SIZE_RANGE) @Max(value = 30, message = MessageConstants.PAGE_SIZE_RANGE) Integer pageSize,
            @AuthenticationPrincipal Jwt jwt) throws SkillException {
        Integer userId = authenticatedUserId(jwt);
        Page<UserSkillWishDTO> wishList = skillService.getUserWishList(userId, query, category, pageNo, pageSize);
        return new ResponseEntity<Page<UserSkillWishDTO>>(wishList, HttpStatus.OK);
    }

    /**
     * Returns the caller's skill card with optional filters and explicit
     * pagination.
     */
    @GetMapping("/skill-card")
    public ResponseEntity<Page<UserSkillDTO>> getUserSkillCard(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") @NotNull(message = MessageConstants.REQUIRED) @Min(value = 0, message = MessageConstants.PAGE_NUMBER_MIN) Integer pageNo,
            @RequestParam(defaultValue = "10") @NotNull(message = MessageConstants.REQUIRED) @Min(value = 5, message = MessageConstants.PAGE_SIZE_RANGE) @Max(value = 30, message = MessageConstants.PAGE_SIZE_RANGE) Integer pageSize,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        Page<UserSkillDTO> skillCard = skillService.getUserSkillCard(userId, query, category,
                pageNo, pageSize);
        return new ResponseEntity<Page<UserSkillDTO>>(skillCard, HttpStatus.OK);
    }

    /**
     * Returns catalog matches; blank filters are ignored and pagination is bounded
     * by validation.
     */
    @GetMapping("/skill-set")
    public ResponseEntity<Page<SkillDTO>> getSkillSet(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") @NotNull(message = MessageConstants.REQUIRED) @Min(value = 0, message = MessageConstants.PAGE_NUMBER_MIN) Integer pageNo,
            @RequestParam(defaultValue = "10") @NotNull(message = MessageConstants.REQUIRED) @Min(value = 5, message = MessageConstants.PAGE_SIZE_RANGE) @Max(value = 30, message = MessageConstants.PAGE_SIZE_RANGE) Integer pageSize) {
        Page<SkillDTO> skills = skillService.getSkillSet(query, category, pageNo, pageSize);
        return new ResponseEntity<Page<SkillDTO>>(skills, HttpStatus.OK);
    }

    /**
     * Creates a card entry when request ID is absent, otherwise updates an entry
     * owned by the authenticated user. The service rejects duplicates and
     * proficiency downgrades and refreshes statuses for all matching wishes.
     */
    @PostMapping("/skill-card")
    public ResponseEntity<UserSkillDTO> addOrUpdateSkillToSkillCard(
            @RequestBody @Valid UserSkillRequestDTO userSkillRequest,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        UserSkillDTO userSkillResult = skillService.addOrUpdateSkillToSkillCard(userSkillRequest, userId);
        HttpStatus status = userSkillRequest.getId() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return new ResponseEntity<UserSkillDTO>(userSkillResult, status);
    }

    /**
     * Creates or updates one target-level wish; duplicate targets are rejected
     * while other levels may coexist.
     */
    @PostMapping("/wish-list")
    public ResponseEntity<UserSkillWishDTO> addOrUpdateSkillToWishList(
            @RequestBody @Valid UserSkillWishRequestDTO wishListEntry,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        UserSkillWishDTO wishListEntryResult = skillService.addOrUpdateSkillToWishList(wishListEntry, userId);
        HttpStatus status = wishListEntry.getId() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return new ResponseEntity<UserSkillWishDTO>(wishListEntryResult, status);
    }

    /**
     * Adds the requested proficiency from an active wish, or raises the matching
     * existing card entry. A lower requested level is rejected; all wishes for
     * the skill are then reevaluated. Returns 200 because this operation may
     * either create or update the card entry.
     */
    @PostMapping("/wish-list/move-to-skill-card")
    public ResponseEntity<UserSkillDTO> moveWishToSkillCard(
            @RequestBody @Valid MoveWishToSkillCardRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        UserSkillDTO result = skillService.moveWishToSkillCard(request, userId);
        return ResponseEntity.ok(result);
    }

    /**
     * Creates or updates the shared catalog entry; authorization policy is supplied
     * by the security configuration.
     */
    @PostMapping("/skill-set")
    public ResponseEntity<SkillDTO> addOrUpdateSkillToSkillSet(@RequestBody @Valid SkillSetRequestDTO skillDTO) {
        SkillDTO skillDTOResult = skillService.addOrUpdateSkillToSkillSet(skillDTO);
        HttpStatus status = skillDTO.getId() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return new ResponseEntity<SkillDTO>(skillDTOResult, status);
    }

    /**
     * Saves a pending suggestion attributed to the authenticated user for later
     * review.
     */
    @PostMapping("/suggestions")
    public ResponseEntity<String> suggestSkill(@RequestBody @Valid SkillSuggestionRequestDTO skillDTO,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        String result = skillService.suggestSkill(skillDTO, userId);
        return new ResponseEntity<String>(result, HttpStatus.OK);
    }

    /** Returns all or status-filtered suggestions with validated pagination. */
    @GetMapping("/suggestions")
    public ResponseEntity<Page<SkillSuggestionDTO>> getSkillSuggestions(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = MessageConstants.PAGE_NUMBER_MIN) Integer pageNo,
            @RequestParam(defaultValue = "10") @Min(value = 5, message = MessageConstants.PAGE_SIZE_RANGE) @Max(value = 30, message = MessageConstants.PAGE_SIZE_RANGE) Integer pageSize) {
        Page<SkillSuggestionDTO> skillSuggestions = skillService.getSkillSuggestions(status, pageNo, pageSize);
        return new ResponseEntity<Page<SkillSuggestionDTO>>(skillSuggestions, HttpStatus.OK);
    }

    /**
     * Reviews only a pending suggestion; approval inserts its skill into the
     * catalog transactionally.
     */
    @PatchMapping("/suggestions/{suggestionId}/status")
    public ResponseEntity<SkillSuggestionDTO> updateSkillSuggestionStatus(
            @PathVariable Integer suggestionId,
            @RequestBody @Valid SkillSuggestionStatusRequest request) {
        SkillSuggestionDTO updatedSuggestion = skillService.updateSkillSuggestionStatus(suggestionId,
                request.getStatus());
        return ResponseEntity.ok(updatedSuggestion);
    }

    /**
     * Rejects missing authentication and reads the user ID claim used for ownership
     * checks.
     */
    private Integer authenticatedUserId(Jwt jwt) {
        if (jwt == null) {
            throw new BadCredentialsException("Authentication required.");
        }
        Object claim = jwt.getClaim(JWTService.USER_ID);
        if (claim instanceof Number userId) {
            return userId.intValue();
        }
        throw new BadCredentialsException("Authenticated token has no valid user ID.");
    }

}
