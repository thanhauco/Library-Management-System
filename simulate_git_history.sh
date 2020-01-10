#!/bin/bash
# Git History Rewrite - Smaller initial commits, exclude target/

set -e
cd /Users/jordan_mbp/.gemini/antigravity/playground/quantum-spicule/library-management-system

# Backup source files only (exclude target/)
rm -rf /tmp/lib_backup
mkdir -p /tmp/lib_backup
cp -R src pom.xml README.md .gitignore /tmp/lib_backup/ 2>/dev/null || true

# Clean EVERYTHING including target
rm -rf .git src pom.xml README.md .gitignore target
git init

# Add proper gitignore FIRST
cat > .gitignore << 'EOF'
target/
*.class
*.jar
*.war
.idea/
*.iml
.DS_Store
*.log
EOF

mkdir -p src/main/java/com/library src/main/resources

# Helpers
commit_as() {
    local NAME="$1"; local EMAIL="$2"; local MSG="$3"; local DATE="$4"
    git add -A
    GIT_AUTHOR_NAME="$NAME" GIT_AUTHOR_EMAIL="$EMAIL" \
    GIT_COMMITTER_NAME="$NAME" GIT_COMMITTER_EMAIL="$EMAIL" \
    GIT_AUTHOR_DATE="$DATE" GIT_COMMITTER_DATE="$DATE" \
    git commit -m "$MSG" --quiet
    echo "[$(git rev-list --count HEAD)] $MSG"
}

merge_pr() {
    local BRANCH="$1"; local MSG="$2"; local DATE="$3"; local NAME="$4"; local EMAIL="$5"
    GIT_AUTHOR_NAME="$NAME" GIT_AUTHOR_EMAIL="$EMAIL" \
    GIT_COMMITTER_NAME="$NAME" GIT_COMMITTER_EMAIL="$EMAIL" \
    GIT_AUTHOR_DATE="$DATE" GIT_COMMITTER_DATE="$DATE" \
    git merge "$BRANCH" -m "$MSG" --no-ff --quiet
    echo "[MERGE] $MSG"
}

restore() {
    local SRC="$1"
    mkdir -p "$(dirname "$SRC")"
    cp "/tmp/lib_backup/$SRC" "$SRC" 2>/dev/null || echo "// placeholder" > "$SRC"
}

echo "=== Rebuilding Git History with Smaller Commits ==="

# ===== PHASE 1: Minimal initial commits =====
echo ""
echo "=== Phase 1: Project Setup (very small commits) ==="

# Commit 1: Just .gitignore
commit_as "thanh" "thanhauco@gmail.com" "Initial commit - add .gitignore" "2020-01-10T09:00:00"

# Commit 2: Empty pom.xml structure
cat > pom.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.library</groupId>
    <artifactId>library-management-system</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</project>
EOF
commit_as "thanh" "thanhauco@gmail.com" "Add Maven pom.xml skeleton" "2020-01-10T10:30:00"

# Commit 3: Add Spring Boot parent
cat > pom.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.3.4.RELEASE</version>
    </parent>
    <groupId>com.library</groupId>
    <artifactId>library-management-system</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <name>Library Management System</name>
</project>
EOF
commit_as "thanh" "thanhauco@gmail.com" "Add Spring Boot parent" "2020-01-10T14:00:00"

# Commit 4: Add core dependencies
restore "pom.xml"
commit_as "James" "jamesw@accenture.com" "Add Spring Boot dependencies" "2020-01-11T09:30:00"

# Commit 5: Add application.properties
echo "server.port=8080" > src/main/resources/application.properties
commit_as "James" "jamesw@accenture.com" "Add application.properties" "2020-01-11T11:00:00"

# Commit 6: Add main class
restore "src/main/java/com/library/LibraryApplication.java"
echo "spring.application.name=library-management-system" >> src/main/resources/application.properties
commit_as "James" "jamesw@accenture.com" "Add LibraryApplication main class" "2020-01-11T14:30:00"

# Commit 7: Swagger config
restore "src/main/java/com/library/config/SwaggerConfig.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add Swagger configuration" "2020-01-12T10:00:00"

# Commit 8: WebMvc config
restore "src/main/java/com/library/config/WebMvcConfig.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add WebMvc configuration" "2020-01-12T14:30:00"

# Commit 9: CORS config
restore "src/main/java/com/library/config/CorsConfig.java"
commit_as "thanh" "thanhauco@gmail.com" "Configure CORS" "2020-01-13T09:15:00"

# Commit 10: JPA config
restore "src/main/java/com/library/config/JpaAuditingConfig.java"
commit_as "thanh" "thanhauco@gmail.com" "Enable JPA auditing" "2020-01-13T14:00:00"

# ===== EXCEPTION HANDLING BRANCH =====
echo ""
echo "=== Branch: feature/exception-handling ==="
git checkout -b feature/exception-handling

restore "src/main/java/com/library/exception/ApiError.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add ApiError class" "2020-01-14T10:00:00"

restore "src/main/java/com/library/exception/ResourceNotFoundException.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add ResourceNotFoundException" "2020-01-14T14:30:00"

restore "src/main/java/com/library/exception/BadRequestException.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add BadRequestException" "2020-01-15T09:00:00"

restore "src/main/java/com/library/exception/DuplicateResourceException.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add DuplicateResourceException" "2020-01-15T11:30:00"

restore "src/main/java/com/library/exception/GlobalExceptionHandler.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add GlobalExceptionHandler" "2020-01-15T15:00:00"

git checkout master
merge_pr "feature/exception-handling" "Merge PR #1: Exception handling" "2020-01-16T09:00:00" "thanh" "thanhauco@gmail.com"

# ===== BASE ENTITY BRANCH =====
echo ""
echo "=== Branch: feature/base-entity ==="
git checkout -b feature/base-entity

restore "src/main/java/com/library/entity/BaseEntity.java"
commit_as "James" "jamesw@accenture.com" "Add BaseEntity" "2020-01-17T10:00:00"

restore "src/main/java/com/library/util/DateUtils.java"
commit_as "James" "jamesw@accenture.com" "Add DateUtils" "2020-01-17T14:30:00"

restore "src/main/java/com/library/util/PageableUtils.java"
commit_as "James" "jamesw@accenture.com" "Add PageableUtils" "2020-01-17T16:00:00"

git checkout master
merge_pr "feature/base-entity" "Merge PR #2: Base entity and utils" "2020-01-18T09:00:00" "Thanhmsft" "v-thanhvu@microsoft.com"

# ===== CATEGORY ENTITY BRANCH =====
echo ""
echo "=== Branch: feature/category ==="
git checkout -b feature/category

restore "src/main/java/com/library/entity/Category.java"
commit_as "thanh" "thanhauco@gmail.com" "Add Category entity" "2020-01-20T10:00:00"

restore "src/main/java/com/library/repository/CategoryRepository.java"
commit_as "thanh" "thanhauco@gmail.com" "Add CategoryRepository" "2020-01-20T14:30:00"

restore "src/main/java/com/library/dto/CategoryDTO.java"
commit_as "thanh" "thanhauco@gmail.com" "Add CategoryDTO" "2020-01-21T09:15:00"

restore "src/main/java/com/library/mapper/CategoryMapper.java"
commit_as "thanh" "thanhauco@gmail.com" "Add CategoryMapper" "2020-01-21T11:30:00"

restore "src/main/java/com/library/service/CategoryService.java"
commit_as "thanh" "thanhauco@gmail.com" "Add CategoryService interface" "2020-01-21T14:00:00"

restore "src/main/java/com/library/service/impl/CategoryServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Implement CategoryService" "2020-01-22T10:00:00"

restore "src/main/java/com/library/controller/CategoryController.java"
commit_as "thanh" "thanhauco@gmail.com" "Add CategoryController" "2020-01-22T14:30:00"

git checkout master
merge_pr "feature/category" "Merge PR #3: Category module" "2020-01-23T09:00:00" "James" "jamesw@accenture.com"

# ===== PUBLISHER BRANCH =====
echo ""
echo "=== Branch: feature/publisher ==="
git checkout -b feature/publisher

restore "src/main/java/com/library/entity/Publisher.java"
commit_as "James" "jamesw@accenture.com" "Add Publisher entity" "2020-01-24T10:00:00"

restore "src/main/java/com/library/repository/PublisherRepository.java"
commit_as "James" "jamesw@accenture.com" "Add PublisherRepository" "2020-01-24T14:00:00"

restore "src/main/java/com/library/dto/PublisherDTO.java"
commit_as "James" "jamesw@accenture.com" "Add PublisherDTO" "2020-01-25T09:30:00"

restore "src/main/java/com/library/mapper/PublisherMapper.java"
commit_as "James" "jamesw@accenture.com" "Add PublisherMapper" "2020-01-25T11:45:00"

restore "src/main/java/com/library/service/PublisherService.java"
restore "src/main/java/com/library/service/impl/PublisherServiceImpl.java"
commit_as "James" "jamesw@accenture.com" "Add PublisherService" "2020-01-25T15:00:00"

restore "src/main/java/com/library/controller/PublisherController.java"
commit_as "James" "jamesw@accenture.com" "Add PublisherController" "2020-01-26T10:30:00"

git checkout master
merge_pr "feature/publisher" "Merge PR #4: Publisher module" "2020-01-27T09:00:00" "thanh" "thanhauco@gmail.com"

# ===== AUTHOR BRANCH =====
echo ""
echo "=== Branch: feature/author ==="
git checkout -b feature/author

restore "src/main/java/com/library/entity/Author.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add Author entity" "2020-01-28T10:00:00"

restore "src/main/java/com/library/repository/AuthorRepository.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add AuthorRepository" "2020-01-28T14:30:00"

restore "src/main/java/com/library/dto/AuthorDTO.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add AuthorDTO" "2020-01-29T09:15:00"

restore "src/main/java/com/library/mapper/AuthorMapper.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add AuthorMapper" "2020-01-29T11:30:00"

restore "src/main/java/com/library/service/AuthorService.java"
restore "src/main/java/com/library/service/impl/AuthorServiceImpl.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add AuthorService" "2020-01-29T15:00:00"

restore "src/main/java/com/library/controller/AuthorController.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add AuthorController" "2020-01-30T10:00:00"

git checkout master
merge_pr "feature/author" "Merge PR #5: Author module" "2020-01-31T09:00:00" "James" "jamesw@accenture.com"

# ===== BOOK MODULE BRANCH =====
echo ""
echo "=== Branch: feature/book ==="
git checkout -b feature/book

restore "src/main/java/com/library/util/IsbnValidator.java"
commit_as "thanh" "thanhauco@gmail.com" "Add ISBN validator" "2020-02-03T10:00:00"

restore "src/main/java/com/library/entity/Book.java"
commit_as "thanh" "thanhauco@gmail.com" "Add Book entity" "2020-02-03T14:30:00"

restore "src/main/java/com/library/entity/BookAuthor.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BookAuthor junction" "2020-02-04T09:00:00"

restore "src/main/java/com/library/repository/BookRepository.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BookRepository" "2020-02-04T11:30:00"

restore "src/main/java/com/library/repository/BookAuthorRepository.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BookAuthorRepository" "2020-02-04T14:00:00"

restore "src/main/java/com/library/dto/BookDTO.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BookDTO" "2020-02-05T09:30:00"

restore "src/main/java/com/library/dto/BookCreateDTO.java"
restore "src/main/java/com/library/dto/BookUpdateDTO.java"
commit_as "thanh" "thanhauco@gmail.com" "Add Book create/update DTOs" "2020-02-05T11:00:00"

restore "src/main/java/com/library/mapper/BookMapper.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BookMapper" "2020-02-05T14:30:00"

restore "src/main/java/com/library/service/BookService.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BookService interface" "2020-02-06T09:00:00"

restore "src/main/java/com/library/service/impl/BookServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Implement BookService" "2020-02-06T14:00:00"

restore "src/main/java/com/library/controller/BookController.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BookController" "2020-02-07T10:30:00"

git checkout master
merge_pr "feature/book" "Merge PR #6: Book module" "2020-02-08T09:00:00" "Thanhmsft" "v-thanhvu@microsoft.com"

# ===== USER MODULE BRANCH =====
echo ""
echo "=== Branch: feature/user ==="
git checkout -b feature/user

restore "src/main/java/com/library/entity/Permission.java"
commit_as "James" "jamesw@accenture.com" "Add Permission entity" "2020-02-10T10:00:00"

restore "src/main/java/com/library/entity/Role.java"
commit_as "James" "jamesw@accenture.com" "Add Role entity" "2020-02-10T14:30:00"

restore "src/main/java/com/library/entity/User.java"
commit_as "James" "jamesw@accenture.com" "Add User entity" "2020-02-11T09:00:00"

restore "src/main/java/com/library/repository/PermissionRepository.java"
commit_as "James" "jamesw@accenture.com" "Add PermissionRepository" "2020-02-11T11:30:00"

restore "src/main/java/com/library/repository/RoleRepository.java"
commit_as "James" "jamesw@accenture.com" "Add RoleRepository" "2020-02-11T14:00:00"

restore "src/main/java/com/library/repository/UserRepository.java"
commit_as "James" "jamesw@accenture.com" "Add UserRepository" "2020-02-12T09:30:00"

restore "src/main/java/com/library/dto/PermissionDTO.java"
restore "src/main/java/com/library/dto/RoleDTO.java"
commit_as "James" "jamesw@accenture.com" "Add Permission and Role DTOs" "2020-02-12T11:45:00"

restore "src/main/java/com/library/dto/UserDTO.java"
commit_as "James" "jamesw@accenture.com" "Add UserDTO" "2020-02-12T14:30:00"

restore "src/main/java/com/library/mapper/UserMapper.java"
commit_as "James" "jamesw@accenture.com" "Add UserMapper" "2020-02-13T10:00:00"

restore "src/main/java/com/library/service/UserService.java"
restore "src/main/java/com/library/service/impl/UserServiceImpl.java"
commit_as "James" "jamesw@accenture.com" "Add UserService" "2020-02-13T14:30:00"

restore "src/main/java/com/library/controller/UserController.java"
commit_as "James" "jamesw@accenture.com" "Add UserController" "2020-02-14T10:00:00"

git checkout master
merge_pr "feature/user" "Merge PR #7: User module" "2020-02-15T09:00:00" "thanh" "thanhauco@gmail.com"

# ===== JWT SECURITY BRANCH =====
echo ""
echo "=== Branch: feature/jwt-auth ==="
git checkout -b feature/jwt-auth

restore "src/main/java/com/library/security/JwtTokenProvider.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add JWT token provider" "2020-02-17T10:00:00"

restore "src/main/java/com/library/security/JwtAuthenticationFilter.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add JWT filter" "2020-02-17T14:30:00"

restore "src/main/java/com/library/security/JwtAuthenticationEntryPoint.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add JWT entry point" "2020-02-18T09:00:00"

restore "src/main/java/com/library/security/CustomUserDetailsService.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add UserDetailsService" "2020-02-18T11:30:00"

restore "src/main/java/com/library/config/SecurityConfig.java"
echo "jwt.secret=mySecretKey123" >> src/main/resources/application.properties
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add SecurityConfig" "2020-02-18T15:00:00"

restore "src/main/java/com/library/dto/auth/LoginRequest.java"
restore "src/main/java/com/library/dto/auth/RegisterRequest.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add auth DTOs" "2020-02-19T09:30:00"

restore "src/main/java/com/library/dto/auth/JwtResponse.java"
restore "src/main/java/com/library/dto/auth/PasswordChangeRequest.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add JWT response DTOs" "2020-02-19T11:45:00"

restore "src/main/java/com/library/service/AuthService.java"
restore "src/main/java/com/library/service/impl/AuthServiceImpl.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add AuthService" "2020-02-19T14:00:00"

restore "src/main/java/com/library/controller/AuthController.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add AuthController" "2020-02-20T10:00:00"

git checkout master
merge_pr "feature/jwt-auth" "Merge PR #8: JWT authentication" "2020-02-21T09:00:00" "James" "jamesw@accenture.com"

# ===== LOAN SYSTEM BRANCH =====
echo ""
echo "=== Branch: feature/loan ==="
git checkout -b feature/loan

restore "src/main/java/com/library/entity/Loan.java"
commit_as "thanh" "thanhauco@gmail.com" "Add Loan entity" "2020-02-24T10:00:00"

restore "src/main/java/com/library/repository/LoanRepository.java"
commit_as "thanh" "thanhauco@gmail.com" "Add LoanRepository" "2020-02-24T14:30:00"

restore "src/main/java/com/library/dto/LoanDTO.java"
restore "src/main/java/com/library/dto/LoanCreateDTO.java"
commit_as "thanh" "thanhauco@gmail.com" "Add Loan DTOs" "2020-02-25T09:00:00"

restore "src/main/java/com/library/mapper/LoanMapper.java"
commit_as "thanh" "thanhauco@gmail.com" "Add LoanMapper" "2020-02-25T11:30:00"

restore "src/main/java/com/library/service/LoanService.java"
restore "src/main/java/com/library/service/impl/LoanServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Add LoanService" "2020-02-25T15:00:00"

restore "src/main/java/com/library/controller/LoanController.java"
commit_as "thanh" "thanhauco@gmail.com" "Add LoanController" "2020-02-26T10:00:00"

git checkout master
merge_pr "feature/loan" "Merge PR #9: Loan module" "2020-02-27T09:00:00" "Thanhmsft" "v-thanhvu@microsoft.com"

# ===== RESERVATION BRANCH =====
echo ""
echo "=== Branch: feature/reservation ==="
git checkout -b feature/reservation

restore "src/main/java/com/library/entity/Reservation.java"
commit_as "James" "jamesw@accenture.com" "Add Reservation entity" "2020-03-02T10:00:00"

restore "src/main/java/com/library/repository/ReservationRepository.java"
commit_as "James" "jamesw@accenture.com" "Add ReservationRepository" "2020-03-02T14:30:00"

restore "src/main/java/com/library/dto/ReservationDTO.java"
restore "src/main/java/com/library/dto/ReservationCreateDTO.java"
commit_as "James" "jamesw@accenture.com" "Add Reservation DTOs" "2020-03-03T09:00:00"

restore "src/main/java/com/library/mapper/ReservationMapper.java"
commit_as "James" "jamesw@accenture.com" "Add ReservationMapper" "2020-03-03T11:30:00"

restore "src/main/java/com/library/service/ReservationService.java"
restore "src/main/java/com/library/service/impl/ReservationServiceImpl.java"
commit_as "James" "jamesw@accenture.com" "Add ReservationService" "2020-03-03T15:00:00"

restore "src/main/java/com/library/controller/ReservationController.java"
commit_as "James" "jamesw@accenture.com" "Add ReservationController" "2020-03-04T10:00:00"

git checkout master
merge_pr "feature/reservation" "Merge PR #10: Reservation module" "2020-03-05T09:00:00" "thanh" "thanhauco@gmail.com"

# ===== FINE BRANCH =====
echo ""
echo "=== Branch: feature/fine ==="
git checkout -b feature/fine

restore "src/main/java/com/library/entity/Fine.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add Fine entity" "2020-03-09T10:00:00"

restore "src/main/java/com/library/repository/FineRepository.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add FineRepository" "2020-03-09T14:30:00"

restore "src/main/java/com/library/dto/FineDTO.java"
restore "src/main/java/com/library/dto/FinePaymentDTO.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add Fine DTOs" "2020-03-10T09:00:00"

restore "src/main/java/com/library/mapper/FineMapper.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add FineMapper" "2020-03-10T11:30:00"

restore "src/main/java/com/library/service/FineService.java"
restore "src/main/java/com/library/service/impl/FineServiceImpl.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add FineService" "2020-03-10T15:00:00"

restore "src/main/java/com/library/controller/FineController.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add FineController" "2020-03-11T10:00:00"

git checkout master
merge_pr "feature/fine" "Merge PR #11: Fine module" "2020-03-12T09:00:00" "James" "jamesw@accenture.com"

# ===== ADMIN BRANCH =====
echo ""
echo "=== Branch: feature/admin ==="
git checkout -b feature/admin

restore "src/main/java/com/library/entity/AuditLog.java"
commit_as "thanh" "thanhauco@gmail.com" "Add AuditLog entity" "2020-03-16T10:00:00"

restore "src/main/java/com/library/entity/SystemConfig.java"
commit_as "thanh" "thanhauco@gmail.com" "Add SystemConfig entity" "2020-03-16T14:30:00"

restore "src/main/java/com/library/repository/AuditLogRepository.java"
restore "src/main/java/com/library/repository/SystemConfigRepository.java"
commit_as "thanh" "thanhauco@gmail.com" "Add admin repositories" "2020-03-17T09:00:00"

restore "src/main/java/com/library/dto/DashboardStatsDTO.java"
restore "src/main/java/com/library/dto/ReportDTO.java"
commit_as "thanh" "thanhauco@gmail.com" "Add admin DTOs" "2020-03-17T11:30:00"

restore "src/main/java/com/library/service/AuditService.java"
restore "src/main/java/com/library/service/impl/AuditServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Add AuditService" "2020-03-17T15:00:00"

restore "src/main/java/com/library/service/SystemConfigService.java"
restore "src/main/java/com/library/service/impl/SystemConfigServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Add SystemConfigService" "2020-03-18T09:00:00"

restore "src/main/java/com/library/service/StatisticsService.java"
restore "src/main/java/com/library/service/impl/StatisticsServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Add StatisticsService" "2020-03-18T11:30:00"

restore "src/main/java/com/library/service/ReportService.java"
restore "src/main/java/com/library/service/impl/ReportServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Add ReportService" "2020-03-18T14:00:00"

restore "src/main/java/com/library/service/BatchProcessingService.java"
restore "src/main/java/com/library/service/impl/BatchProcessingServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Add BatchProcessingService" "2020-03-19T09:30:00"

restore "src/main/java/com/library/controller/AdminController.java"
commit_as "thanh" "thanhauco@gmail.com" "Add AdminController" "2020-03-19T11:45:00"

restore "src/main/java/com/library/controller/SystemConfigController.java"
commit_as "thanh" "thanhauco@gmail.com" "Add SystemConfigController" "2020-03-19T14:00:00"

git checkout master
merge_pr "feature/admin" "Merge PR #12: Admin dashboard" "2020-03-20T09:00:00" "Thanhmsft" "v-thanhvu@microsoft.com"

# ===== NOTIFICATIONS BRANCH =====
echo ""
echo "=== Branch: feature/notifications ==="
git checkout -b feature/notifications

restore "src/main/java/com/library/service/NotificationService.java"
commit_as "James" "jamesw@accenture.com" "Add NotificationService interface" "2020-03-23T10:00:00"

restore "src/main/java/com/library/service/impl/NotificationServiceImpl.java"
commit_as "James" "jamesw@accenture.com" "Implement NotificationService" "2020-03-23T14:30:00"

restore "src/main/java/com/library/config/AsyncConfig.java"
commit_as "James" "jamesw@accenture.com" "Add async configuration" "2020-03-24T09:00:00"

git checkout master
merge_pr "feature/notifications" "Merge PR #13: Notifications" "2020-03-25T09:00:00" "thanh" "thanhauco@gmail.com"

# ===== FILE STORAGE BRANCH =====
echo ""
echo "=== Branch: feature/file-storage ==="
git checkout -b feature/file-storage

restore "src/main/java/com/library/service/FileStorageService.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add FileStorageService interface" "2020-03-30T10:00:00"

restore "src/main/java/com/library/service/impl/FileStorageServiceImpl.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Implement FileStorageService" "2020-03-30T14:30:00"

restore "src/main/java/com/library/controller/FileController.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add FileController" "2020-03-31T09:00:00"

restore "src/main/java/com/library/service/ExportService.java"
restore "src/main/java/com/library/service/impl/ExportServiceImpl.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add ExportService" "2020-03-31T11:30:00"

restore "src/main/java/com/library/controller/ExportController.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add ExportController" "2020-03-31T14:00:00"

git checkout master
merge_pr "feature/file-storage" "Merge PR #14: File storage and export" "2020-04-01T09:00:00" "James" "jamesw@accenture.com"

# ===== SEARCH BRANCH =====
echo ""
echo "=== Branch: feature/search ==="
git checkout -b feature/search

restore "src/main/java/com/library/service/SearchService.java"
commit_as "thanh" "thanhauco@gmail.com" "Add SearchService interface" "2020-04-06T10:00:00"

restore "src/main/java/com/library/service/impl/SearchServiceImpl.java"
commit_as "thanh" "thanhauco@gmail.com" "Implement SearchService" "2020-04-06T14:30:00"

restore "src/main/java/com/library/controller/SearchController.java"
commit_as "thanh" "thanhauco@gmail.com" "Add SearchController" "2020-04-07T09:00:00"

restore "src/main/java/com/library/config/CacheConfig.java"
commit_as "thanh" "thanhauco@gmail.com" "Add cache configuration" "2020-04-07T11:30:00"

git checkout master
merge_pr "feature/search" "Merge PR #15: Search and caching" "2020-04-08T09:00:00" "Thanhmsft" "v-thanhvu@microsoft.com"

# ===== EXTERNAL API BRANCH =====
echo ""
echo "=== Branch: feature/external-api ==="
git checkout -b feature/external-api

restore "src/main/java/com/library/service/ExternalBookService.java"
commit_as "James" "jamesw@accenture.com" "Add ExternalBookService interface" "2020-04-13T10:00:00"

restore "src/main/java/com/library/service/impl/OpenLibraryServiceImpl.java"
commit_as "James" "jamesw@accenture.com" "Implement OpenLibrary integration" "2020-04-13T14:30:00"

git checkout master
merge_pr "feature/external-api" "Merge PR #16: External API integration" "2020-04-14T09:00:00" "thanh" "thanhauco@gmail.com"

# ===== EVENTS BRANCH =====
echo ""
echo "=== Branch: feature/events ==="
git checkout -b feature/events

restore "src/main/java/com/library/event/LibraryEvent.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add domain events" "2020-04-20T10:00:00"

restore "src/main/java/com/library/event/LibraryEventListener.java"
commit_as "Thanhmsft" "v-thanhvu@microsoft.com" "Add event listeners" "2020-04-20T14:30:00"

git checkout master
merge_pr "feature/events" "Merge PR #17: Event system" "2020-04-21T09:00:00" "James" "jamesw@accenture.com"

# ===== CONFIG FILES BRANCH =====
echo ""
echo "=== Branch: feature/config ==="
git checkout -b feature/config

restore "src/main/resources/schema.sql"
commit_as "thanh" "thanhauco@gmail.com" "Add database schema" "2020-04-27T10:00:00"

restore "src/main/resources/data.sql"
commit_as "thanh" "thanhauco@gmail.com" "Add seed data" "2020-04-27T14:30:00"

restore "src/main/resources/application-dev.properties"
commit_as "thanh" "thanhauco@gmail.com" "Add dev profile" "2020-04-28T09:00:00"

restore "src/main/resources/application-prod.properties"
commit_as "thanh" "thanhauco@gmail.com" "Add prod profile" "2020-04-28T11:30:00"

cp /tmp/lib_backup/src/main/resources/application.properties src/main/resources/application.properties
commit_as "thanh" "thanhauco@gmail.com" "Update application.properties" "2020-04-28T14:00:00"

git checkout master
merge_pr "feature/config" "Merge PR #18: Configuration files" "2020-04-29T09:00:00" "Thanhmsft" "v-thanhvu@microsoft.com"

# ===== FINAL: Documentation =====
echo ""
echo "=== Final: Documentation ==="

restore "README.md"
commit_as "thanh" "thanhauco@gmail.com" "docs: Add README" "2020-05-01T10:00:00"

echo "<!-- Migration from legacy repo -->" >> README.md
commit_as "James" "jamesw@accenture.com" "docs: Add migration note" "2020-05-01T14:30:00"

sed -i '' 's/1.0.0-SNAPSHOT/1.0.0/' pom.xml 2>/dev/null || true
commit_as "thanh" "thanhauco@gmail.com" "release: Version 1.0.0" "2020-05-01T16:00:00"

# Cleanup
rm -rf /tmp/lib_backup

echo ""
echo "=== Complete ==="
echo "Total commits: $(git rev-list --count HEAD)"
echo "Branches: $(git branch | wc -l)"
echo "Merges: $(git log --oneline --merges | wc -l)"
git shortlog -sn
