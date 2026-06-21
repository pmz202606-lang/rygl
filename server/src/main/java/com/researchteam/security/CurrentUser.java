package com.researchteam.security;
import java.security.Principal;
import java.util.Set;
public record CurrentUser(long userId, String username, Long memberId, Set<String> roles, Set<String> permissions) implements Principal {
 @Override public String getName(){return username;}
}

