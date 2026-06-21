package com.researchteam.modules.system;
import com.researchteam.common.ApiResponse; import com.researchteam.domain.PermissionEntity; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/v1/permissions") public class PermissionController {private final SystemService s;public PermissionController(SystemService s){this.s=s;}@GetMapping @PreAuthorize("hasAuthority('system:permission:read')") ApiResponse<List<PermissionEntity>> list(){return ApiResponse.ok(s.permissions());}}

