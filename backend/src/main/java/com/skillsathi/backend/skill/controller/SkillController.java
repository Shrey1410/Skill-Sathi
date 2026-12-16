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

import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionStatusRequest;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishDTO;
import com.skillsathi.backend.skill.service.SkillService;

@RestController
@RequestMapping("/api/v1/skill")
public class SkillController {

    private final SkillService skillService;

    SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    /**
     * Endpoint will return all the Skills added in the WishList corresponding to
     * a particular user. The user ID is available from the authenticated principal.
     * 
     * @param jwt authenticated principal
     * @return user's wish-list skills
     */
    @GetMapping("/wish-list")
    public ResponseEntity<Page<UserSkillWishDTO>> getUserWishList(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        Page<UserSkillWishDTO> wishList = skillService.getUserWishList(userId, query, category);
        return new ResponseEntity<Page<UserSkillWishDTO>>(wishList, HttpStatus.OK);
    }

    /**
     * Returns the authenticated user's skill card, which contains their skills.
     * 
     * @param jwt authenticated principal
     * @return user's skill card
     */
    @GetMapping("/skill-card")
    public ResponseEntity<Page<UserSkillDTO>> getUserSkillCard(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        Page<UserSkillDTO> skillCard = skillService.getUserSkillCard(userId, query, category);
        return new ResponseEntity<Page<UserSkillDTO>>(skillCard, HttpStatus.OK);
    }

    /**
     * Adds a skill to the authenticated user's skill card.
     * 
     * @param userSkill skill and user skill details
     * @param jwt       authenticated principal
     * @return added skill card entry
     */
    @PostMapping("/skill-card")
    public ResponseEntity<UserSkillDTO> addSkillToSkillCard(@RequestBody UserSkillDTO userSkill, @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        UserSkillDTO userSkillResult = skillService.addSkillToSkillCard(userSkill, userId);
        return new ResponseEntity<UserSkillDTO>(userSkillResult, HttpStatus.CREATED);
    }

    /**
     * Adds a skill to the authenticated user's wish list.
     * 
     * @param wishListEntry skill and target proficiency details
     * @param jwt           authenticated principal
     * @return added wish-list entry
     */
    @PostMapping("/wish-list")
    public ResponseEntity<UserSkillWishDTO> addSkillToWishList(@RequestBody UserSkillWishDTO wishListEntry, @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authenticatedUserId(jwt);
        UserSkillWishDTO wishListEntryResult = skillService.addSkillToWishList(wishListEntry, userId);
        return new ResponseEntity<UserSkillWishDTO>(wishListEntryResult, HttpStatus.CREATED);
    }

    /**
     * Adds a skill to the shared skill set library. This endpoint is currently
     * public;
     * it is intended to require administrator authentication once admin login is
     * available.
     * 
     * @param skillSet skill catalog details
     * @return created catalog skill
     */
    @PostMapping("/skill-set")
    public ResponseEntity<SkillDTO> addSkillToSkillSet(@RequestBody SkillDTO skillDTO) {
        SkillDTO skillDTOResult = skillService.addSkillToSkillSet(skillDTO);
        return new ResponseEntity<SkillDTO>(skillDTOResult, HttpStatus.CREATED);
    }

    /**
     * Submits a skill suggestion from the authenticated user for administrator
     * review.
     * A new suggestion entity is expected to track CREATED, APPROVED, and REJECTED
     * statuses.
     * 
     * @param skillSet proposed skill details
     * @param jwt      authenticated principal
     * @return created suggestion
     */
    @PostMapping("/suggestions")
    public ResponseEntity<String> suggestSkill(@RequestBody SkillDTO skillDTO,
            @AuthenticationPrincipal Jwt jwt) {
                Integer userId = authenticatedUserId(jwt);
                String result = skillService.suggestSkill(skillDTO, userId);
                return new ResponseEntity<String>(result, HttpStatus.OK);
    }

    /**
     * Fetches skill suggestions for administrator review. This endpoint is public
     * for now;
     * it is intended to be restricted to administrators when admin authentication
     * is added.
     * 
     * @param status optional suggestion status filter
     * @return matching skill suggestions
     */
    @GetMapping("/suggestions")
    public ResponseEntity<Page<SkillSuggestionDTO>> getSkillSuggestions(@RequestParam(required = false) String status) {
        Page<SkillSuggestionDTO> skillSuggestions = skillService.getSkillSuggestions(status);
        return new ResponseEntity<Page<SkillSuggestionDTO>>(skillSuggestions, HttpStatus.OK);
    }

    /** Updates a pending suggestion to APPROVED or REJECTED. Admin authorization is enforced by security config. */
    @PatchMapping("/suggestions/{suggestionId}/status")
    public ResponseEntity<SkillSuggestionDTO> updateSkillSuggestionStatus(
            @PathVariable Integer suggestionId,
            @RequestBody SkillSuggestionStatusRequest request) {
        SkillSuggestionDTO updatedSuggestion = skillService.updateSkillSuggestionStatus(suggestionId,
                request.getStatus());
        return ResponseEntity.ok(updatedSuggestion);
    }

    /**
     * Returns the shared skill set catalog, optionally filtered by query and category.
     *
     * @param query    optional skill name or description search text
     * @param category optional skill category filter
     * @return matching catalog skills
     */
    @GetMapping("/skill-set")
    public ResponseEntity<Page<SkillDTO>> getSkillSet(@RequestParam(required = false) String query,
            @RequestParam(required = false) String category) {
        Page<SkillDTO> skills = skillService.getSkillSet(query, category);
        return new ResponseEntity<Page<SkillDTO>>(skills, HttpStatus.OK);
    }

    private Integer authenticatedUserId(Jwt jwt) {
        if (jwt == null) {
            throw new BadCredentialsException("Authentication required.");
        }
        return jwt.getClaim("userId");
    }

}
