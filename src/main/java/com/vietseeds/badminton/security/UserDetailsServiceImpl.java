package com.vietseeds.badminton.security;

import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final PlayerRepository playerRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Player player = playerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Player not found: " + email));
        return build(player);
    }

    public UserDetails loadUserById(Long id) {
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Player not found: " + id));
        return build(player);
    }

    private UserDetails build(Player player) {
        return new User(
                player.getId().toString(),
                player.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + player.getRole().name()))
        );
    }
}
