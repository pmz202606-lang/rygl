package com.researchteam.modules.system;
import com.researchteam.common.ApiResponse; import com.researchteam.security.CurrentUser; import jakarta.validation.Valid; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/v1/users")
public class UserController {
 private final SystemService service;public UserController(SystemService s){service=s;}
 @GetMapping @PreAuthorize("hasAuthority('system:user:read')") ApiResponse<List<SystemDtos.UserView>> list(){return ApiResponse.ok(service.users());}
 @PostMapping @PreAuthorize("hasAuthority('system:user:create')") ApiResponse<SystemDtos.UserView> create(@Valid @RequestBody SystemDtos.CreateUserRequest r,@AuthenticationPrincipal CurrentUser u){return ApiResponse.ok(service.create(r,u));}
 @PutMapping("/{id}/member") @PreAuthorize("hasAuthority('system:user:update')") ApiResponse<SystemDtos.UserView> bindMember(@PathVariable long id,@Valid @RequestBody SystemDtos.BindMemberRequest r){return ApiResponse.ok(service.bindMember(id,r));}
 @DeleteMapping("/{id}") @PreAuthorize("hasAuthority('system:user:update')") ApiResponse<Void> deleteStudentAccount(@PathVariable long id,@RequestParam int version,@AuthenticationPrincipal CurrentUser u){service.deleteStudentAccount(id,version,u);return ApiResponse.ok(null);}
}
