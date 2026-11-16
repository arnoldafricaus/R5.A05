package tp1.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tp1.entity.Utilisateur;
import tp1.repository.UtilisateurRepository;
import tp1.security.JwtDTO;
import tp1.security.TokenGenerator;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenGenerator tokenGenerator;

    public AuthController(
            AuthenticationManager authenticationManager,
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            TokenGenerator tokenGenerator) {
        this.authenticationManager = authenticationManager;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenGenerator = tokenGenerator;
    }

    @PostMapping("/inscription")
    public ResponseEntity<String> inscrire(@RequestBody Utilisateur request) {
        if (request.getUsername() == null || request.getUsername().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body("Username et mot de passe obligatoires.");
        }
        if (utilisateurRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("Nom d'utilisateur deja utilise.");
        }

        String role = request.getRole();
        if (role == null || role.isBlank()) {
            role = "ROLE_USER";
        } else if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }

        Utilisateur utilisateur = new Utilisateur(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                role);
        utilisateurRepository.save(utilisateur);
        return ResponseEntity.ok("Utilisateur enregistre avec succes.");
    }

    @PostMapping("/connexion")
    public ResponseEntity<JwtDTO> connecter(@RequestBody Utilisateur request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenGenerator.generateJwtToken(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return ResponseEntity.ok(new JwtDTO(jwt, userDetails.getUsername(), roles));
    }
}
