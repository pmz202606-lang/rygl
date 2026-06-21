package com.researchteam.modules.system;
import com.researchteam.common.ApiResponse; import com.researchteam.domain.RoleEntity; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/v1/roles") public class RoleController {private final SystemService s;public RoleController(SystemService s){this.s=s;}@GetMapping @PreAuthorize("hasAuthority('system:role:read')") ApiResponse<List<RoleEntity>> list(){return ApiResponse.ok(s.roles());}}

