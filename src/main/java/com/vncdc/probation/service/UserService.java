package com.vncdc.probation.service;

import com.vncdc.probation.common.JwtTokenProvider;
import com.vncdc.probation.common.MessageUtils;
import com.vncdc.probation.dto.UserDTO;
import com.vncdc.probation.dto.WalletDTO;
import com.vncdc.probation.dto.request.RegisterRequest;
import com.vncdc.probation.dto.response.LoginResponse;
import com.vncdc.probation.dto.response.RegisterResponse;
import com.vncdc.probation.error.BussinessException;
import com.vncdc.probation.error.ResourceAlreadyExistsException;
import com.vncdc.probation.mapper.UserMapper;
import com.vncdc.probation.model.User;
import com.vncdc.probation.model.Wallet;
import com.vncdc.probation.repository.UserRepository;
import com.vncdc.probation.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final WalletRepository walletRepository;
    private final JwtTokenProvider tokenProvider;


    @Transactional
    public RegisterResponse register(RegisterRequest req) {

        if (userRepository.existsByUserName(req.getUserName())) {
            throw new ResourceAlreadyExistsException(MessageUtils.getMessage("REGISTER_001"));
        }

        if (userRepository.existsByLicensePlate(req.getLicensePlate())) {
            throw new ResourceAlreadyExistsException(MessageUtils.getMessage("REGISTER_004"));
        }

        User user = User.builder()
                .userName(req.getUserName())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .licensePlate(req.getLicensePlate())
                .createdAt(LocalDateTime.now())
                .build();
        try {

            User savedUser = userRepository.save(user);
            Wallet wallet = Wallet.builder()
                    .userId(savedUser.getId())
                    .balance(BigDecimal.ZERO)
                    .updatedAt(LocalDateTime.now())
                    .build();

            Wallet savedWallet =walletRepository.save(wallet);

            return RegisterResponse.builder()
                    .user(savedUser.toDomain())
                    .wallet(savedWallet.toDomain())
                    .build();

        }catch (DataIntegrityViolationException e) {
            throw new ResourceAlreadyExistsException(MessageUtils.getMessage("REGISTER_002"));
        }catch(Exception e){
            throw new BussinessException(MessageUtils.getMessage("REGISTER_003"));
        }
    }

    @Transactional
    public LoginResponse login(String userName, String password){

        User user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new BussinessException(MessageUtils.getMessage("LOGIN_FAILED")));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BussinessException(MessageUtils.getMessage("LOGIN_FAILED"));
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String jwt = tokenProvider.generateToken(user.getUserName());


        WalletDTO wallet = walletRepository.findByUserId(user.getId())
                .map(Wallet::toDomain)
                .orElse(null);

        return new LoginResponse(jwt, user.toDomain(), wallet);
    }
}
