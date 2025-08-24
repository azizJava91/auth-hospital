package com.ms.auth.service.impl;

import com.ms.auth.entity.User;
import com.ms.auth.jwt.CustoUserDetails;
import com.ms.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor

public class CustomUserDetailsService implements UserDetailsService {

    private  final UserRepository userRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByPhoneNumber(username);

        if (user == null) {

            throw new UsernameNotFoundException("Istifadəçi mövcud deyil");
        }

        return new CustoUserDetails(user.getPhoneNumber(),user.getPassword());
    }
}
