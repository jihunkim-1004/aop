package com.example.aop.controller;

import com.example.aop.model.User;
import com.example.aop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User API", description = "사용자 관리 API")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "사용자 조회", description = "ID로 사용자 정보를 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
    })
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(
            @Parameter(description = "사용자 ID", required = true) @PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "사용자 생성", description = "새로운 사용자를 생성합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "생성 성공",
                    content = @Content(schema = @Schema(implementation = User.class)))
    })
    @PostMapping
    public ResponseEntity<User> createUser(
            @Parameter(description = "사용자 이름", required = true) @RequestParam String name,
            @Parameter(description = "사용자 이메일", required = true) @RequestParam String email) {
        User user = userService.createUser(name, email);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "사용자 수정", description = "기존 사용자 정보를 수정합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "수정 성공"),
            @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
    })
    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(
            @Parameter(description = "사용자 ID", required = true) @PathVariable Long id,
            @Parameter(description = "변경할 이름", required = true) @RequestParam String name) {
        userService.updateUser(id, name);
        return ResponseEntity.ok("사용자 업데이트 완료");
    }

    @Operation(summary = "사용자 삭제", description = "사용자를 삭제합니다. (AOP 테스트용: 음수 ID는 예외 발생)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "삭제 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 (예: 음수 ID)")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(
            @Parameter(description = "사용자 ID", required = true) @PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("사용자 삭제 완료");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("오류: " + e.getMessage());
        }
    }

    @Operation(summary = "데이터 처리", description = "데이터를 처리합니다. (AOP @Around 테스트용)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "처리 성공")
    })
    @GetMapping("/process")
    public ResponseEntity<String> processData(
            @Parameter(description = "처리할 데이터", required = true) @RequestParam String data) {
        String result = userService.processData(data);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "느린 작업 테스트", description = "성능 모니터링 어노테이션 테스트용 (임계값: 2000ms)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "처리 성공")
    })
    @GetMapping("/slow")
    public ResponseEntity<String> slowOperation(
            @Parameter(description = "입력 데이터", required = true) @RequestParam String input) {
        String result = userService.slowOperation(input);
        return ResponseEntity.ok(result);
    }
}
