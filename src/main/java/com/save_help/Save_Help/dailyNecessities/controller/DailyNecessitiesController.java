package com.save_help.Save_Help.dailyNecessities.controller;

import com.save_help.Save_Help.dailyNecessities.dto.*;
import com.save_help.Save_Help.dailyNecessities.entity.*;
import com.save_help.Save_Help.dailyNecessities.repository.DailyNecessitiesDonationPointHistoryRepository;
import com.save_help.Save_Help.dailyNecessities.service.*;
import com.save_help.Save_Help.user.entity.User;
import com.save_help.Save_Help.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/necessities")
public class DailyNecessitiesController {

    private final DailyNecessitiesService necessitiesService;
    private final UserNecessityRequestService requestService;
    private final DailyNecessitiesStockService stockService;
    private final DailyNecessitiesStatisticsService statisticsService;
    private final DailyNecessitiesReportService reportService;
    private final DailyNecessitiesDonationService donationService;
    private final DailyNecessitiesCenterMessageService messageService;
    private final DailyNecessitiesUserRequestMessageService userRequestMessageService;
    private final DailyNecessitiesRestockForecastService restockForecastService;
    private final DailyNecessitiesAutoReorderService dailyNecessitiesAutoReorderService;
    private final UserRepository userRepository;
    private final DailyNecessitiesDonationPointHistoryRepository historyRepository;
    private final DailyNecessitiesDeliveryService deliveryService;
    private final DailyNecessitiesNotificationService necessitiesNotificationService;
    private final DailyNecessitiesSubscriptionService subscriptionService;


    public DailyNecessitiesController(
            DailyNecessitiesService necessitiesService,
            UserNecessityRequestService requestService,
            DailyNecessitiesStockService stockService,
            DailyNecessitiesStatisticsService statisticsService,
            DailyNecessitiesReportService reportService,
            DailyNecessitiesDonationService donationService, DailyNecessitiesCenterMessageService messageService, DailyNecessitiesUserRequestMessageService userRequestMessageService, DailyNecessitiesRestockForecastService restockForecastService, DailyNecessitiesAutoReorderService dailyNecessitiesAutoReorderService, UserRepository userRepository, DailyNecessitiesDonationPointHistoryRepository historyRepository, DailyNecessitiesDeliveryService deliveryService, DailyNecessitiesNotificationService necessitiesNotificationService, DailyNecessitiesSubscriptionService subscriptionService) {
        this.necessitiesService = necessitiesService;
        this.requestService = requestService;
        this.stockService = stockService;
        this.statisticsService = statisticsService;
        this.reportService = reportService;
        this.donationService = donationService;
        this.messageService = messageService;
        this.userRequestMessageService = userRequestMessageService;
        this.restockForecastService = restockForecastService;
        this.dailyNecessitiesAutoReorderService = dailyNecessitiesAutoReorderService;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
        this.deliveryService = deliveryService;
        this.necessitiesNotificationService = necessitiesNotificationService;
        this.subscriptionService = subscriptionService;
    }

    // ------------------------------------
    // 기본 CRUD
    // ------------------------------------

    @Operation(summary = "전체 생필품 조회", description = "등록된 모든 생필품 정보를 조회합니다.")
    @GetMapping("/getAllDailyNecessities")
    public List<DailyNecessitiesDto> getAll() {
        return necessitiesService.getAll();
    }

    @Operation(summary = "ID로 생필품 조회", description = "생필품 ID를 통해 단건 조회합니다.")
    @GetMapping("/{id}")
    public DailyNecessitiesDto getById(@PathVariable Long id) {
        return necessitiesService.getById(id);
    }

    @Operation(summary = "카테고리별 생필품 조회", description = "카테고리 정보를 통해 해당 카테고리의 생필품 목록을 조회합니다.")
    @GetMapping("/category/{category}")
    public List<DailyNecessitiesDto> getByCategory(@PathVariable DailyNecessitiesCategory category) {
        return necessitiesService.getByCategory(category);
    }

    @Operation(summary = "이름으로 생필품 검색", description = "입력한 이름으로 생필품을 검색합니다.")
    @GetMapping("/search")
    public List<DailyNecessitiesDto> searchByName(@RequestParam String name) {
        return necessitiesService.searchByName(name);
    }

    @Operation(summary = "생필품 등록", description = "새로운 생필품을 등록합니다.")
    @PostMapping("/create")
    public DailyNecessitiesDto create(@RequestBody DailyNecessitiesDto dto) {
        return necessitiesService.create(dto);
    }

    @Operation(summary = "생필품 수정", description = "ID에 해당하는 생필품 정보를 수정합니다.")
    @PutMapping("/{id}")
    public DailyNecessitiesDto update(@PathVariable Long id, @RequestBody DailyNecessitiesDto dto) {
        return necessitiesService.update(id, dto);
    }

    @Operation(summary = "생필품 삭제", description = "ID에 해당하는 생필품을 삭제합니다.")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        necessitiesService.delete(id);
    }

    // ------------------------------------
    // 재고 관리
    // ------------------------------------

    @Operation(summary = "재고 감소", description = "사용자가 생필품을 신청할 때 재고를 감소시킵니다.")
    @PostMapping("/{itemId}/reduce")
    public ResponseEntity<DailyNecessities> reduceStock(
            @PathVariable Long itemId,
            @RequestParam Long userId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(stockService.reduceStock(itemId, userId, quantity));
    }

    @Operation(summary = "사용자에 의한 재고 추가", description = "사용자가 생필품을 기부하거나 입고할 때 재고를 추가합니다.")
    @PostMapping("/{itemId}/add/user")
    public ResponseEntity<DailyNecessities> addStockByUser(
            @PathVariable Long itemId,
            @RequestParam Long userId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(stockService.addStock(itemId, userId, quantity));
    }

    @Operation(summary = "관리자에 의한 재고 추가", description = "관리자가 생필품 재고를 추가합니다.")
    @PostMapping("/{itemId}/add/admin")
    public ResponseEntity<DailyNecessities> addStockByAdmin(
            @PathVariable Long itemId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(necessitiesService.addStock(itemId, quantity));
    }

    @Operation(summary = "부족한 재고 조회", description = "부족한 생필품 재고를 조회합니다.")
    @GetMapping("/low-stock")
    public ResponseEntity<List<DailyNecessities>> getLowStockItems(
            @RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(necessitiesService.getLowStockItems(threshold));
    }

    @Operation(summary = "생필품 히스토리 조회", description = "등록된 특정한 생필품 히스토리를 조회합니다.")
    @GetMapping("/history/item/{itemId}")
    public ResponseEntity<List<DailyNecessitiesHistory>> getHistoryByItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(stockService.getHistoryByItem(itemId));
    }

    @Operation(summary = "생필품 유통기한 조회", description = "등록된 생필품의 유통기한을 조회합니다.")
    @GetMapping("/period")
    public ResponseEntity<List<DailyNecessitiesHistory>> getHistoryByPeriod(
            @RequestParam String start,
            @RequestParam String end) {
        return ResponseEntity.ok(stockService.getHistoryByPeriod(
                LocalDateTime.parse(start), LocalDateTime.parse(end)
        ));
    }

    // ------------------------------------
    // 통계
    // ------------------------------------

    @Operation(summary = "생필품 지원처의 재고 수량을 조회", description = "생필품 지원처의 재고 수량을 조회합니다.")
    @GetMapping("/center")
    public ResponseEntity<List<StockStatisticsDto>> getStockByCenter() {
        return ResponseEntity.ok(statisticsService.getStockByCenter());
    }

    // ------------------------------------
    // 센터별 품목 조회
    // ------------------------------------
    @Operation(summary = "센터별 생필품 품목 조회", description = "센터별 생필품 품목들을 조회합니다")
    @GetMapping("/center/{centerId}")
    public ResponseEntity<List<DailyNecessitiesDto>> getByCenter(@PathVariable Long centerId) {
        List<DailyNecessitiesDto> list = necessitiesService.getByCenter(centerId);
        return ResponseEntity.ok(list);
    }

    // ------------------------------------
    // 사용자 자동 신청
    // ------------------------------------

    @Operation(summary = "생필품 사용자 자동 신청", description = "생필품을 자동 신청 합니다")
    @PostMapping("/request")
    public ResponseEntity<UserNecessityRequestResponseDto> createRequest(
            @RequestBody UserNecessityRequestDto requestDto) {
        UserNecessityRequest request = requestService.createRequest(
                requestDto.getUserId(),
                requestDto.getItemId(),
                requestDto.getQuantity()
        );
        return ResponseEntity.ok(UserNecessityRequestResponseDto.fromEntity(request));
    }

    @Operation(summary = "사용자가 신청한 생필품 조회", description = "사용자가 신청한 생필품들을 조회합니다.")
    @GetMapping("/request/user/{userId}")
    public ResponseEntity<List<UserNecessityRequestResponseDto>> getRequestsByUser(@PathVariable Long userId) {
        List<UserNecessityRequestResponseDto> responses = requestService.getRequestsByUser(userId)
                .stream()
                .map(UserNecessityRequestResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "생필품 신청 상태 변경", description = "생필품 신청 상태를 변경합니다")
    @PatchMapping("/request/{requestId}")
    public ResponseEntity<String> updateRequestStatus(
            @PathVariable Long requestId,
            @RequestParam UserNecessityRequest.RequestStatus status) {
        requestService.updateRequestStatus(requestId, status);
        return ResponseEntity.ok("신청 상태가 변경되었습니다.");
    }

    // ------------------------------------
    // 관리자용 승인 / 거절
    // ------------------------------------
    @Operation(summary = "생필품 품목 승인이 pending된 품목들을 조회", description = "생필품 품목 승인이 pending된 품목들을 조회합니다")
    @GetMapping("/admin/pending-items")
    public ResponseEntity<List<DailyNecessities>> getPendingItems() {
        List<DailyNecessities> list = necessitiesService.getAllForAdmin().stream()
                .filter(item -> item.getApprovalStatus() == DailyNecessities.ApprovalStatus.PENDING)
                .toList();
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "생필품 품목을 승인시킵니다", description = "생필품 품목을 승인시킵니다")
    @PatchMapping("/admin/{id}/approve")
    public ResponseEntity<String> approveItem(@PathVariable Long id) {
        necessitiesService.approveItem(id);
        return ResponseEntity.ok("품목 승인 완료");
    }

    @Operation(summary = "생필품 품목 거부", description = "생필품 품목을 거부합니다")
    @PatchMapping("/admin/{id}/reject")
    public ResponseEntity<String> rejectItem(@PathVariable Long id) {
        necessitiesService.rejectItem(id);
        return ResponseEntity.ok("품목 거부 완료");
    }

    // ------------------------------------
    // 사용자 기부 기능
    // ------------------------------------

    // 1. 기부 요청
    @Operation(summary = "사용자 기부 요청", description = "사용자가 생필품 지원처에 기부를 요청합니다")
    @PostMapping("/donation")
    public DailyNecessitiesDonationResponseDto donate(@RequestBody DailyNecessitiesDonationRequestDto requestDto) {
        DailyNecessitiesDonation donation = donationService.donate(
                requestDto.getDonorId(),
                requestDto.getCenterId(),
                requestDto.getName(),
                requestDto.getCategory(),
                requestDto.getUnit(),
                requestDto.getQuantity()
        );
        return DailyNecessitiesDonationResponseDto.fromEntity(donation);
    }

    // 2. 관리자 승인
    @Operation(summary = "관리자 기부 승인", description = "관리자가 기부를 승인합니다")
    @PatchMapping("/donation/{id}/approve")
    public DailyNecessitiesDonationResponseDto approveDonation(@PathVariable Long id) {
        DailyNecessitiesDonation donation = donationService.approve(id);
        return DailyNecessitiesDonationResponseDto.fromEntity(donation);
    }

    // 3. 관리자 거부
    @Operation(summary = "생필품 관리자 거부", description = "생필품 관리자 거부 기능 입니다.")
    @PatchMapping("/donation/{id}/reject")
    public DailyNecessitiesDonationResponseDto rejectDonation(@PathVariable Long id) {
        DailyNecessitiesDonation donation = donationService.reject(id);
        return DailyNecessitiesDonationResponseDto.fromEntity(donation);
    }

    // 4. 승인 대기 목록 조회
    @Operation(summary = "생필품 기부 승인 대기 목록 조회", description = "생필품 기부 승인 대기 목록을 조회합니다")
    @GetMapping("/donation/pending")
    public List<DailyNecessitiesDonationResponseDto> getPendingDonations() {
        return donationService.getPendingDonations()
                .stream()
                .map(DailyNecessitiesDonationResponseDto::fromEntity)
                .toList();
    }

    // 5. 사용자 본인 기부 내역 조회
    @Operation(summary = "사용자 본인 기부 내역 조회", description = "사용자 본인이 기부한 내역을 조회합니다")
    @GetMapping("/donation/my")
    public List<DailyNecessitiesDonationResponseDto> getMyDonations(@RequestParam Long userId) {
        return donationService.getMyDonations(userId)
                .stream()
                .map(DailyNecessitiesDonationResponseDto::fromEntity)
                .toList();
    }

    // ------------------------------------
    // 생필품 지원처가 사용자에게 생필품 지원 관련 메시지 전송
    // ------------------------------------

    // 센터 → 사용자 메시지 전송
    @Operation(summary = "센터에서 사용자에게 메시지 전송", description = "센터가 특정 사용자에게 생필품 관련 안내 메시지를 전송합니다.")
    @PostMapping("/centerMessages/send")
    public ResponseEntity<DailyNecessitiesCenterMessageDto> sendMessage(
            @RequestParam Long centerId,
            @RequestParam Long userId,
            @RequestParam String message
    ) {
        return ResponseEntity.ok(messageService.sendMessage(centerId, userId, message));
    }

    // 사용자 메시지 조회
    @Operation(summary = "사용자 메시지 조회", description = "사용자가 받은 메시지 목록을 조회합니다.")
    @GetMapping("/centerMessages/user/{userId}")
    public ResponseEntity<List<DailyNecessitiesCenterMessageDto>> getUserMessages(@PathVariable Long userId) {
        return ResponseEntity.ok(messageService.getMessagesForUser(userId));
    }

    // 메시지 읽음 처리
    @Operation(summary = "메시지 읽음 처리", description = "해당 메시지를 읽음 처리 상태로 변경합니다.")
    @PatchMapping("/centerMessages/{id}/read")
    public ResponseEntity<String> markMessageRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return ResponseEntity.ok("메시지를 읽음 처리했습니다.");
    }

    // ------------------------------------
    // 사용자가 생필품 지원처에 생필품 요청 메시지 전송
    // ------------------------------------

    // 1️. 사용자 요청 메시지 생성
    @Operation(summary = "사용자 요청 메시지 전송", description = "사용자가 생필품 지원처에 요청 메시지를 전송합니다.")
    @PostMapping("/user-requests/send")
    public ResponseEntity<DailyNecessitiesUserRequestMessageDto> sendRequest(
            @RequestParam Long userId,
            @RequestParam Long centerId,
            @RequestParam String message
    ) {
        return ResponseEntity.ok(userRequestMessageService.create(userId, centerId, message));
    }

    // 2. 센터가 받은 요청 조회
    @Operation(summary = "센터에서 받은 요청 조회", description = "센터가 받은 사용자 요청 메시지 목록을 조회합니다.")
    @GetMapping("/user-requests/center/{centerId}")
    public ResponseEntity<List<DailyNecessitiesUserRequestMessageDto>> getRequestsForCenter(@PathVariable Long centerId) {
        return ResponseEntity.ok(userRequestMessageService.getRequestsForCenter(centerId));
    }

    // 3️. 사용자가 보낸 요청 조회
    @Operation(summary = "사용자가 보낸 요청 조회", description = "사용자가 보낸 요청 메시지 목록을 조회합니다.")
    @GetMapping("/user-requests/user/{userId}")
    public ResponseEntity<List<DailyNecessitiesUserRequestMessageDto>> getRequestsMessageByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userRequestMessageService.getRequestsByUser(userId));
    }

    // 4️. 요청 처리 완료
    @Operation(summary = "요청 처리 완료", description = "센터에서 해당 요청 메시지를 처리 완료 상태로 변경합니다.")
    @PatchMapping("/user-requests/{id}/processed")
    public ResponseEntity<String> markAsProcessed(@PathVariable Long id) {
        userRequestMessageService.markAsProcessed(id);
        return ResponseEntity.ok("요청 처리 완료 상태로 변경했습니다.");
    }

    //-----------------------------------------
    //자동 재고 예측 및 발주 제안 기능
    //----------------------------------------

    // 1. 발주 제안 목록 조회
    @Operation(summary = "발주 제안 목록 조회", description = "부족이 예상되는 품목의 자동 발주 제안 목록을 조회합니다.")
    @GetMapping("/forecast/suggestions")
    public ResponseEntity<List<DailyNecessitiesRestockSuggestion>> getSuggestions() {
        return ResponseEntity.ok(restockForecastService.getPendingSuggestions());
    }

    // 2. 발주 제안 승인
    @Operation(summary = "발주 제안 승인", description = "관리자가 발주 제안을 승인합니다.")
    @PatchMapping("/forecast/suggestions/{id}/approve")
    public ResponseEntity<String> approveSuggestion(@PathVariable Long id) {
        restockForecastService.approveSuggestion(id);
        return ResponseEntity.ok("발주 제안이 승인되었습니다.");
    }

    //3. 발주 제안 거절
    @Operation(summary = "발주 제안 거절", description = "관리자가 발주 제안을 거절합니다.")
    @PatchMapping("/forecast/suggestions/{id}/reject")
    public ResponseEntity<String> rejectSuggestion(@PathVariable Long id) {
        restockForecastService.rejectSuggestion(id);
        return ResponseEntity.ok("발주 제안이 거절되었습니다.");
    }

    //-------------------------------
    // 생필품 자동 재신청
    //----------------------------------
    @Operation(summary = "자동 재신청 설정 생성", description = "사용자가 특정 품목을 일정 주기로 자동 신청하도록 설정합니다.")
    @PostMapping("/createSetting")
    public ResponseEntity<AutoReorderSetting> createSetting(
            @RequestParam Long userId,
            @RequestParam Long itemId,
            @RequestParam int quantity,
            @RequestParam int intervalDays
    ) {
        return ResponseEntity.ok(dailyNecessitiesAutoReorderService.createSetting(userId, itemId, quantity, intervalDays));
    }

    @Operation(summary = "자동 재신청 설정 비활성화", description = "사용자의 자동 재신청 기능을 중단합니다.")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivate(@PathVariable Long id) {
        dailyNecessitiesAutoReorderService.deactivate(id);
        return ResponseEntity.ok("자동 재신청이 비활성화되었습니다.");
    }

    @Operation(summary = "사용자 자동 재신청 설정 조회", description = "사용자의 모든 자동 재신청 설정을 조회합니다.")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AutoReorderSetting>> getUserSettings(@PathVariable Long userId) {
        return ResponseEntity.ok(dailyNecessitiesAutoReorderService.getUserSettings(userId));
    }

    //-------------------------------
    // 사용자 맞춤 생필품 추천
    //----------------------------------

    @Operation(summary = "사용자 맞춤 생필품 추천", description = "사용자의 신청 이력을 기반으로 자주 신청한 생필품 카테고리에서 품목을 추천합니다.")
    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<List<DailyNecessitiesDto>> getRecommendations(@PathVariable Long userId) {
        List<DailyNecessitiesDto> recommendations = necessitiesService.getRecommendationsForUser(userId);
        return ResponseEntity.ok(recommendations);
    }

    //-------------------------------
    // 사용자 생필품 기부 내역 히스토리 조회
    //----------------------------------

    @Operation(summary = "사용자 생필품 기부 내역 히스토리 조회", description = "사용자의 생필품 기부 내역을 기반으로 기부 내역을 조회합니다.")
    @GetMapping("/donations/points/history/{userId}")
    public ResponseEntity<List<DonationPointHistory>> getPointHistory(@PathVariable Long userId) {
        User donor = userRepository.findById(userId).orElseThrow();
        List<DonationPointHistory> history = historyRepository.findByDonor(donor);
        return ResponseEntity.ok(history);
    }

    //-------------------------------
    // 사용자 생필품 배송 상태 변경/조회 기능
    //----------------------------------

    @Operation(summary = "배송 상태 변경", description = "생필품 배송 상태를 변경합니다.")
    @PatchMapping("/delivery/{id}/status")
    public ResponseEntity<String> updateDeliveryStatus(
            @PathVariable Long id,
            @RequestParam DailyNecessitiesDeliveryStatus status) {
        deliveryService.updateStatus(id, status);
        return ResponseEntity.ok("배송 상태가 " + status + "로 변경되었습니다.");
    }

    @Operation(summary = "배송 상태 조회", description = "특정 배송 건의 현재 상태를 조회합니다.")
    @GetMapping("/delivery/{id}/status")
    public ResponseEntity<String> getDeliveryStatus(@PathVariable Long id) {
        DailyNecessitiesDelivery delivery = deliveryService.getDelivery(id);
        return ResponseEntity.ok("현재 배송 상태는 " + delivery.getStatus() + " 입니다.");
    }

    //-------------------------------
    // 사용자 생필품 배송 상태 변경/조회 기능
    //----------------------------------

    @Operation(summary = "센터별 운영 요약", description = "센터의 생필품 재고 현황, 요청 대기, 배송 진행 건수를 요약 조회합니다.")
    @GetMapping("/center/{centerId}/board")
    public ResponseEntity<DailyNecessitiesCenterBoardDto> getCenterBoard(@PathVariable Long centerId) {
        return ResponseEntity.ok(statisticsService.getCenterBoard(centerId));
    }

    //----------------------------------------
    // 긴급 재고 알림 기능
    //----------------------------------------
    @Operation(summary = "긴급 재고 알림 테스트", description = "재고 부족 시 관리자에게 알림을 발송합니다.")
    @PostMapping("/alerts/low-stock")
    public ResponseEntity<String> triggerLowStockAlerts() {
        necessitiesService.alertLowStockItems();
        return ResponseEntity.ok("긴급 재고 알림이 발송되었습니다.");
    }

    //----------------------------------------
    // 사용자 생필품 긴급요청 기능
    //----------------------------------------

    @Operation(summary = "긴급 생필품 요청 생성", description = "사용자가 생필품 긴급 요청을 생성합니다")
    @PostMapping("/emergency-request")
    public ResponseEntity<DailyNecessitiesRequestResponseDto> create(
            @RequestBody DailyNecessitiesRequestCreateDto dto
    ) {
        return ResponseEntity.ok(necessitiesService.create(dto));
    }

    @Operation(summary = "유저 긴급 요청 목록 조회", description = "특정 유저의 긴급 요청 목록을 조회합니다")
    @GetMapping("/emergency-request/user/{userId}")
    public ResponseEntity<List<DailyNecessitiesRequestResponseDto>> byUser(@PathVariable Long userId) {
        return ResponseEntity.ok(necessitiesService.getByUser(userId));
    }

    @Operation(summary = "센터 긴급 요청 목록 조회", description = "특정 센터에 들어온 긴급 요청 목록을 조회합니다(상태 필터 가능)")
    @GetMapping("/emergency-request/center/{centerId}")
    public ResponseEntity<List<DailyNecessitiesRequestResponseDto>> byCenter(
            @PathVariable Long centerId,
            @RequestParam(required = false) DailyNecessitiesRequest.Status status
    ) {
        return ResponseEntity.ok(necessitiesService.getByCenter(centerId, status));
    }

    @Operation(summary = "전체 긴급 요청 조회", description = "상태별로 전체 긴급 요청을 조회합니다(관리자/운영용)")
    @GetMapping("/emergency-request/all")
    public ResponseEntity<List<DailyNecessitiesRequestResponseDto>> byStatus(
            @RequestParam DailyNecessitiesRequest.Status status
    ) {
        return ResponseEntity.ok(necessitiesService.getByStatus(status));
    }

    @Operation(summary = "긴급 요청 상태 변경", description = "센터/관리자가 긴급 요청 상태를 변경합니다")
    @PatchMapping("/emergency-request/{requestId}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long requestId,
            @RequestParam DailyNecessitiesRequest.Status status,
            @RequestParam(required = false) String adminNote
    ) {
        necessitiesService.updateStatus(requestId, status, adminNote);
        return ResponseEntity.ok("긴급 요청 상태 변경 완료");
    }

    @Operation(summary = "긴급 요청 취소", description = "사용자가 본인 긴급 요청을 취소합니다")
    @PatchMapping("/emergency-request/{requestId}/cancel")
    public ResponseEntity<String> cancel(
            @PathVariable Long requestId,
            @RequestParam Long userId
    ) {
        necessitiesService.cancelByUser(requestId, userId);
        return ResponseEntity.ok("긴급 요청 취소 완료");
    }

    @Operation(summary = "생필품 목록 필터 조회(페이징)", description = "센터/카테고리/승인상태/활성여부/키워드로 생필품을 페이징 조회합니다.")
    @GetMapping("/items")
    public ResponseEntity<Page<DailyNecessitiesDto>> getItems(
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) DailyNecessitiesCategory category,
            @RequestParam(required = false) DailyNecessities.ApprovalStatus approvalStatus,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                necessitiesService.searchItems(centerId, category, approvalStatus, active, keyword, PageRequest.of(page, size))
        );
    }

    @Operation(summary = "센터/카테고리별 생필품 조회", description = "특정 센터의 특정 카테고리 생필품을 조회합니다.")
    @GetMapping("/center/{centerId}/category/{category}")
    public ResponseEntity<List<DailyNecessitiesDto>> getByCenterAndCategory(
            @PathVariable Long centerId,
            @PathVariable DailyNecessitiesCategory category
    ) {
        return ResponseEntity.ok(necessitiesService.getByCenterAndCategory(centerId, category));
    }

    @Operation(summary = "사용자 생필품 알림 조회", description = "Kafka 기반 자동 신청 알림을 포함한 생필품 알림 목록을 조회합니다.")
    @GetMapping("/notifications/user/{userId}")
    public ResponseEntity<List<DailyNecessitiesNotificationDto>> getNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(necessitiesNotificationService.getNotifications(userId));
    }

    @Operation(summary = "사용 가능한 생필품 조회", description = "승인되고 활성화되어 있으며 재고가 있고 만료되지 않은 품목만 조회합니다.")
    @GetMapping("/available")
    public ResponseEntity<List<DailyNecessitiesDto>> getAvailableItems() {
        return ResponseEntity.ok(necessitiesService.getAvailableItems());
    }

    @Operation(summary = "특정 생필품 알림 구독")
    @PostMapping("/necessity")
    public ResponseEntity<DailyNecessitiesSubscription> subscribeNecessity(
            @RequestParam Long userId,
            @RequestParam Long necessityId
    ) {
        return ResponseEntity.ok(subscriptionService.subscribeNecessity(userId, necessityId));
    }

    @Operation(summary = "생필품 카테고리 알림 구독")
    @PostMapping("/category")
    public ResponseEntity<DailyNecessitiesSubscription> subscribeCategory(
            @RequestParam Long userId,
            @RequestParam DailyNecessitiesCategory category
    ) {
        return ResponseEntity.ok(subscriptionService.subscribeCategory(userId, category));
    }

    @Operation(summary = "생필품 알림 구독 해제")
    @DeleteMapping("/{subscriptionId}")
    public ResponseEntity<Void> unsubscribe(@PathVariable Long subscriptionId) {
        subscriptionService.unsubscribe(subscriptionId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "센터별 사용 가능한 생필품 조회", description = "승인/활성/재고보유/미만료 상태의 품목만 조회합니다.")
    @GetMapping("/center/{centerId}/available/necessities")
    public ResponseEntity<List<DailyNecessitiesDto>> getAvailableItemsByCenter(@PathVariable Long centerId) {
        return ResponseEntity.ok(necessitiesService.getAvailableItemsByCenter(centerId));
    }

    @Operation(summary = "센터/카테고리/상태 기반 생필품 검색", description = "운영자가 상세 조건으로 생필품을 조회합니다.")
    @GetMapping("/admin/search")
    public ResponseEntity<Page<DailyNecessitiesDto>> adminSearch(
            @RequestParam(required = false) Long centerId,
            @RequestParam(required = false) DailyNecessitiesCategory category,
            @RequestParam(required = false) DailyNecessities.ApprovalStatus approvalStatus,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "7") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(
                necessitiesService.searchItems(
                        centerId,
                        category,
                        approvalStatus,
                        active,
                        keyword,
                        PageRequest.of(page, size)
                )
        );
    }

    @GetMapping("/recommend/{userId}")
    @Operation(summary = "사용자 맞춤 생필품 조회", description = "특정 사용자에게 조건상 적합한 생필품 지원 목록을 조회합니다.")
    public ResponseEntity<List<DailyNecessities>> getRecommendedDailyNecessities(
            @PathVariable Long userId
    ) {
        List<DailyNecessities> response =
                necessitiesService.getRecommendedDailyNecessities(userId);
        return ResponseEntity.ok(response);
    }

    // 임시 주석 처리 -> 코드 리펙토링 필요
    // 사용자 신청 내역 조회
    //@GetMapping("/applications/user/{userId}")
    //public List<DailyNecessityApplication> getUserApplications(@PathVariable Long userId) {
    //    return necessitiesService.getUserApplications(userId);
    //}

    // 사용자가 특정 생필품에 대해 연락 요청 등록
    //@PostMapping("/{necessityId}/contact-request")
    //public DailyNecessitiesContactRequest createContactRequest(
    //        @PathVariable Long necessityId,
    //        @RequestBody DailyNecessitiesContactRequestCreateDto dto
    //) {
    //    return necessitiesService.createContactRequest(necessityId, dto);
    //}

    @Operation(summary = "생필품 자동 신청 결과 조회", description = "특정 생필품의 자동 신청 결과를 조회합니다.")
    @GetMapping("/{necessityId}/auto-applications")
    public ResponseEntity<List<DailyNecessityApplication>> getAutoApplications(
            @PathVariable Long necessityId
    ) {
        return ResponseEntity.ok(
                necessitiesService.getAutoApplications(necessityId)
        );
    }

    @Operation(summary = "사용자별 자동 신청 내역 조회", description = "특정 사용자의 자동 신청 내역을 조회합니다.")
    @GetMapping("/auto-applications/user/{userId}")
    public ResponseEntity<List<DailyNecessityApplication>> getAutoApplicationsByUser(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(necessitiesService.getAutoApplicationsByUser(userId));
    }

    @Operation(summary = "자동신청 승인", description = "대기 중인 자동신청을 승인하고 재고를 차감합니다.")
    @PatchMapping("/auto-applications/{applicationId}/approve")
    public ResponseEntity<String> approveAutoApplication(@PathVariable Long applicationId) {
        necessitiesService.approveAutoApplication(applicationId);
        return ResponseEntity.ok("자동신청 승인 완료");
    }

    @Operation(summary = "최대 재고 초과 품목 조회", description = "최대 재고에 도달한 생필품을 조회합니다.")
    @GetMapping("/full-stock")
    public ResponseEntity<List<DailyNecessitiesDto>> getFullStockItems() {
        return ResponseEntity.ok(necessitiesService.getFullStockItems());
    }

    @Operation(
            summary = "안전 재고 이하 품목 조회",
            description = "각 품목에 설정된 안전 재고 이하의 품목을 조회합니다."
    )
    @GetMapping("/stock/low-by-safety-stock")
    public ResponseEntity<List<DailyNecessitiesDto>>
    getLowStockItemsBySafetyStock() {

        return ResponseEntity.ok(
                necessitiesService.getLowStockItemsBySafetyStock()
        );
    }

    @Operation(
            summary = "pending중인 자동 신청 조회",
            description = "pending중인 자동 신청 목록을 조회합니다."
    )
    @GetMapping("/auto-applications/pending")
    public ResponseEntity<List<DailyNecessityApplication>>
    getPendingAutoApplications() {

        return ResponseEntity.ok(
                necessitiesService.getPendingAutoApplications()
        );
    }

    @Operation(
            summary = "사용자 생필품 신청 조건 확인",
            description = "특정 사용자가 선택한 생필품의 자동 신청 조건을 충족하는지 확인합니다."
    )
    @GetMapping("/eligibility/users/{userId}/necessities/{necessityId}")
    public ResponseEntity<UserEligibilityResult> checkUserEligibility(
            @PathVariable Long userId,
            @PathVariable Long necessityId
    ) {
        UserEligibilityResult result =
                necessitiesService.checkUserEligibility(
                        userId,
                        necessityId
                );

        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "생필품 가용 재고 수량 조회",
            description = "생필품 ID를 사용하여 현재 신청 가능한 재고 수량을 조회합니다."
    )
    @GetMapping("/{necessityId}/available-quantity")
    public ResponseEntity<Integer> getAvailableQuantity(
            @PathVariable Long necessityId
    ) {
        int availableQuantity =
                necessitiesService.getAvailableQuantity(necessityId);

        return ResponseEntity.ok(availableQuantity);
    }

    @Operation(
            summary = "생필품 신청 가능 수량 조회",
            description = "사용자가 요청한 수량과 현재 재고 및 신청 가능 상태를 확인하여 실제 신청 가능한 수량을 반환합니다."
    )
    @GetMapping("/{necessityId}/applicable-quantity")
    public ResponseEntity<Integer> getApplicableQuantity(
            @PathVariable Long necessityId,
            @RequestParam int requestedQuantity
    ) {
        int applicableQuantity =
                necessitiesService.getApplicableQuantity(
                        necessityId,
                        requestedQuantity
                );

        return ResponseEntity.ok(applicableQuantity);
    }

    // 사용자 신청 자격과 요청 수량에 대한 재고를 확인합니다.
    @Operation(
            summary = "사용자 신청 자격 및 요청 수량 확인",
            description = "사용자의 생필품 자동 신청 자격과 요청 수량에 대한 재고 충족 여부를 확인합니다."
    )
    @GetMapping("/eligibility/users/{userId}/necessities/{necessityId}/quantity")
    public ResponseEntity<UserEligibilityResult> checkUserEligibilityWithQuantity(
            @PathVariable("userId") Long userId,
            @PathVariable("necessityId") Long necessityId,
            @RequestParam("quantity") Integer quantity
    ) {
        UserEligibilityResult result =
                necessitiesService.checkUserEligibilityWithQuantity(
                        userId,
                        necessityId,
                        quantity
                );

        return ResponseEntity.ok(result);
    }

    // 생필품 신청 기간을 업데이트합니다.
    @Operation(
            summary = "생필품 신청 기간 업데이트",
            description = "생필품의 신청 시각을 업데이트합니다. "
                    + "생략한 시각은 제한 없음으로 설정됩니다."
    )
    @PatchMapping("/{necessityId}/application-period")
    public ResponseEntity<DailyNecessitiesDto> updateApplicationPeriod(
            @PathVariable("necessityId") Long necessityId,

            @RequestParam(value = "startedAt", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startedAt,

            @RequestParam(value = "endedAt", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endedAt
    ) {
        DailyNecessitiesDto result =
                necessitiesService.updateApplicationPeriod(
                        necessityId,
                        startedAt,
                        endedAt
                );

        return ResponseEntity.ok(result);
    }

    // 센터별 안전 재고 보충 수량을 조회합니다.
    @Operation(
            summary = "센터별 안전 재고 보충 수량 조회",
            description = "센터의 활성화되고 승인된 미만료 품목 중 "
                    + "안전 재고까지 보충이 필요한 품목을 조회합니다. "
                    + "품목 ID와 필요한 보충 수량을 반환합니다."
    )
    @GetMapping("/center/{centerId}/required-stock")
    public ResponseEntity<Map<Long, Integer>> getRequiredStockByCenter(
            @PathVariable("centerId") Long centerId
    ) {
        Map<Long, Integer> requiredStock =
                necessitiesService.getRequiredStockByCenter(centerId);

        return ResponseEntity.ok(requiredStock);
    }

    // 생필품의 안전 재고와 최대 재고를 업데이트합니다.
    @PutMapping("/{necessityId}/stock-policy")
    public ResponseEntity<DailyNecessitiesDto> updateStockPolicy(
            @PathVariable("necessityId") Long necessityId,
            @RequestParam("safetyStock") Integer safetyStock,
            @RequestParam("maxStock") Integer maxStock
    ) {
        DailyNecessitiesDto result =
                necessitiesService.updateStockPolicy(
                        necessityId,
                        safetyStock,
                        maxStock
                );

        return ResponseEntity.ok(result);
    }

    // 카테고리별 신청 가능한 생필품 목록을 조회합니다.
    @GetMapping("/available/category")
    public ResponseEntity<List<DailyNecessitiesDto>> getAvailableItemsByCategory(
            @RequestParam("category") DailyNecessitiesCategory category
    ) {
        List<DailyNecessitiesDto> items =
                necessitiesService.getAvailableItemsByCategory(category);

        return ResponseEntity.ok(items);
    }

    // 센터별 지정된 재고 수량 범위에 해당하는 생필품을 조회합니다.
    @GetMapping("/centers/{centerId}/stock/range")
    public ResponseEntity<List<DailyNecessitiesDto>> getItemsByStockRange(
            @PathVariable("centerId") Long centerId,
            @RequestParam("minStock") int minStock,
            @RequestParam("maxStock") int maxStock
    ) {
        List<DailyNecessitiesDto> items =
                necessitiesService.getItemsByStockRange(
                        centerId,
                        minStock,
                        maxStock
                );

        return ResponseEntity.ok(items);
    }
}
