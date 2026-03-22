# 🛒 Java Servlet/JSP Shopping Mall (Spring MVC Based)

본 프로젝트는 **Spring MVC** 프레임워크와 **Pure JDBC**를 결합하여 구현한 쇼핑몰 웹 애플리케이션입니다. Servlet/JSP의 기본 원리를 유지하면서도 Spring의 DI(Dependency Injection)와 트랜잭션 관리 기능을 활용하여 유지보수성을 극대화한 구조를 가지고 있습니다.

## 🛠 핵심 기술 스택 (Core Tech Stack)

- **Framework:** Spring MVC 6.x (Java Config 기반 설정)
- **Language:** Java 21 (Maven Build)
- **Database:** MySQL 8.x
- **Persistence:** **Pure JDBC** with `DataSourceUtils` (No ORM)
- **View Engine:** JSP 3.0 & JSTL 3.0
- **Security:** jBCrypt (Password Hashing), Servlet Filter (Auth & Admin)
- **Logging:** SLF4J with Logback
- **Build Tool:** Apache Maven

## 🏗 시스템 아키텍처 (System Architecture)

### 1. Spring MVC 기반 요청 처리
- `WebAppInitializer`: `AbstractAnnotationConfigDispatcherServletInitializer`를 상속받아 `DispatcherServlet` 및 Root/Web Context를 설정합니다.
- `WebConfig`: 뷰 리졸버(`InternalResourceViewResolver`) 및 인터셉터를 등록합니다.
- `LayoutInterceptor`: 모든 요청에서 공통 레이아웃을 적용하기 위한 전처리/후처리를 담당합니다.

### 2. 데이터 액세스 및 트랜잭션 관리
- **Pure JDBC Implementation:** `UserRepositoryImpl`, `ProductRepositoryImpl` 등 모든 저장소 계층에서 직접 SQL을 작성하여 성능을 최적화하고 제어권을 확보했습니다.
- **Spring Transaction Management:** 서비스 레이어에서 `@Transactional` 어노테이션을 사용하여 원자성을 보장하며, `DataSourceUtils`를 통해 커넥션을 스레드 단위로 안전하게 공유합니다.

### 3. 보안 및 필터링
- `CharacterEncodingFilter`: 전역 UTF-8 인코딩 설정.
- `LoginCheckFilter`: 세션 기반 로그인 인증 확인.
- `AdminCheckFilter`: 관리자 페이지(`ROLE_ADMIN`) 접근 권한 제어.

## 🌟 주요 도메인 및 기능 (Key Domains & Features)

### 👤 회원 관리 (User Management)
- **로그인/로그아웃:** jBCrypt 해싱을 통한 보안 강화 및 세션 관리.
- **회원가입:** 생년월일, 역할(Admin/User) 기반 가입 프로세스.
- **마이페이지:** 회원 정보 수정 및 활동 내역(포인트, 주소지) 연동.

### 📦 상품 및 카테고리 (Product & Category)
- **상품 관리:** 상품 등록, 이미지 업로드, 페이징 기반 목록 조회.
- **카테고리 시스템:** 상품과 카테고리의 N:M 매핑 및 필터링 기능.
- **최근 본 상품:** 세션을 활용한 최근 조회 이력 관리.

### 💳 주문 및 결제 (Order & Payment)
- **장바구니:** 상품 담기, 수량 조절 및 선택 구매 기능.
- **주문 프로세스:** 주문 생성, 상세 내역 저장, 포인트 적립 및 차감 로직 연동.
- **포인트 시스템:** 구매 시 적립 및 결제 시 차감 기능을 지원하는 포인트 도메인.

### 📍 배송지 관리 (Address Management)
- 회원별 다중 배송지 등록 및 관리 기능.

## 📂 프로젝트 구조 (Detailed Structure)

```text
src/main/java/com/nhnacademy/shoppingmall/
├── common/
│   ├── filter/      # CharacterEncoding, Auth, Admin 필터
│   ├── mvc/         # Spring MVC Config (Web, Root, Initializer)
│   ├── page/        # 공통 페이징 처리 객체
│   └── util/        # DB 연동 및 공통 유틸리티
├── controller/      # 각 도메인별 Spring MVC 컨트롤러
├── user/            # 회원 도메인 (Repository, Service, Domain)
├── product/         # 상품 및 카테고리 도메인
├── cart/            # 장바구니 도메인
├── order/           # 주문 도메인
├── point/           # 포인트 도메인
└── address/         # 배송지 도메인

src/main/webapp/
├── WEB-INF/views/   # JSP 파일 (Layout 기반 구조)
│   ├── admin/       # 관리자 전용 뷰
│   ├── shop/        # 사용자 일반 뷰
│   ├── layout/      # 상하단 공통 레이아웃
│   └── error/       # 예외 처리 페이지
└── resources/       # 이미지 등 정적 자원
```

## 🧪 테스트 (Testing)
- JUnit 5와 Mockito를 활용한 단위 테스트 및 통합 테스트.
