package com.huntingtoncare.chat;

import com.huntingtoncare.security.JwtService;
import com.huntingtoncare.security.RevokedTokenRepository;
import com.huntingtoncare.user.AppUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.time.Instant;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class StompAuthenticationInterceptor implements ChannelInterceptor {
    private static final Pattern CHAT_DESTINATION = Pattern.compile("^/(?:topic|app)/chat/([0-9a-fA-F-]{36})$");
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final RevokedTokenRepository revokedTokens;
    private final ChatService chat;

    public StompAuthenticationInterceptor(JwtService jwtService, UserDetailsService userDetailsService,
                                          RevokedTokenRepository revokedTokens, ChatService chat) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.revokedTokens = revokedTokens;
        this.chat = chat;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) return message;
        if (accessor.getCommand() == StompCommand.CONNECT) authenticate(accessor);
        if (accessor.getCommand() == StompCommand.SUBSCRIBE || accessor.getCommand() == StompCommand.SEND) {
            authorizeDestination(accessor);
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        String authorization = accessor.getFirstNativeHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new MessagingException("Authentication required");
        }
        try {
            Claims claims = jwtService.parse(authorization.substring(7));
            UUID tokenId = UUID.fromString(claims.getId());
            if (revokedTokens.existsByTokenId(tokenId)) {
                throw new MessagingException("Authentication required");
            }
            UserDetails details = userDetailsService.loadUserByUsername(claims.getSubject());
            Authentication authentication = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
            accessor.setUser(authentication);
            if (accessor.getSessionAttributes() != null) {
                accessor.getSessionAttributes().put("tokenId", tokenId);
                accessor.getSessionAttributes().put("tokenExpiresAt", claims.getExpiration().toInstant());
            }
        } catch (JwtException | IllegalArgumentException exception) {
            throw new MessagingException("Authentication required", exception);
        }
    }

    private void authorizeDestination(StompHeaderAccessor accessor) {
        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        if (sessionAttributes == null || !(sessionAttributes.get("tokenId") instanceof UUID tokenId)
                || !(sessionAttributes.get("tokenExpiresAt") instanceof Instant expiresAt)
                || !expiresAt.isAfter(Instant.now()) || revokedTokens.existsByTokenId(tokenId)) {
            throw new MessagingException("Authentication required");
        }
        Authentication authentication = (Authentication) accessor.getUser();
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUser user)) {
            throw new MessagingException("Authentication required");
        }
        String destination = accessor.getDestination();
        Matcher matcher = destination == null ? null : CHAT_DESTINATION.matcher(destination);
        if (matcher == null || !matcher.matches()) {
            throw new MessagingException("Unsupported chat destination");
        }
        chat.assertParticipant(user.getId(), UUID.fromString(matcher.group(1)));
    }
}