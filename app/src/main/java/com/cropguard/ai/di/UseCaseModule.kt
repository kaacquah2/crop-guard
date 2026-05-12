package com.cropguard.ai.di

import com.cropguard.ai.domain.usecase.auth.CheckSessionTimeoutUseCase
import com.cropguard.ai.domain.usecase.auth.LoginUseCase
import com.cropguard.ai.domain.usecase.auth.MarkSessionActiveUseCase
import com.cropguard.ai.domain.usecase.auth.LogoutUseCase
import com.cropguard.ai.domain.usecase.auth.RegisterUseCase
import com.cropguard.ai.domain.usecase.auth.RequestPasswordResetUseCase
import com.cropguard.ai.domain.usecase.auth.ResetPasswordUseCase
import com.cropguard.ai.domain.usecase.auth.VerifyResetCodeUseCase
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.domain.usecase.review.IncrementScanCountUseCase
import com.cropguard.ai.domain.usecase.review.ShouldPromptReviewUseCase
import com.cropguard.ai.data.usecase.scan.AnalyzeImageQualityUseCase
import com.cropguard.ai.data.usecase.scan.SaveScanImageUseCase
import com.cropguard.ai.domain.repository.ModelConfigRepository
import com.cropguard.ai.domain.usecase.scan.ClassifyCropImageUseCase
import com.cropguard.ai.domain.usecase.scan.DeleteScanUseCase
import com.cropguard.ai.domain.usecase.scan.ExportScanReportPdfUseCase
import com.cropguard.ai.domain.usecase.scan.GetDiseaseInfoUseCase
import com.cropguard.ai.domain.usecase.scan.GetScanByIdUseCase
import com.cropguard.ai.domain.usecase.scan.GetScanHistoryUseCase
import com.cropguard.ai.domain.usecase.scan.SaveScanResultUseCase
import com.cropguard.ai.domain.usecase.scan.SyncPendingScansUseCase
import com.cropguard.ai.domain.usecase.settings.ClearCacheUseCase
import com.cropguard.ai.domain.usecase.settings.GetOnboardingCompletedUseCase
import com.cropguard.ai.domain.usecase.settings.GetSettingsUseCase
import com.cropguard.ai.domain.usecase.settings.SetOnboardingCompletedUseCase
import com.cropguard.ai.domain.usecase.settings.UpdateDarkModeUseCase
import com.cropguard.ai.domain.usecase.settings.UpdateLanguageUseCase
import com.cropguard.ai.domain.usecase.settings.UpdateNotificationSettingsUseCase
import com.cropguard.ai.domain.usecase.meta.GetModelVersionUseCase
import com.cropguard.ai.domain.usecase.meta.GetTipsUseCase
import com.cropguard.ai.domain.usecase.user.GetUserProfileUseCase
import com.cropguard.ai.domain.usecase.user.GetUserStatsUseCase
import com.cropguard.ai.domain.usecase.user.UpdateUserProfileUseCase
import com.cropguard.ai.domain.usecase.settings.ObserveLargeTextModeUseCase
import com.cropguard.ai.domain.usecase.settings.SetLargeTextModeUseCase
import com.cropguard.ai.domain.usecase.settings.ObserveShowConfidenceUseCase
import com.cropguard.ai.domain.usecase.settings.SetShowConfidenceUseCase
import com.cropguard.ai.domain.usecase.settings.ObserveOfflineModeUseCase
import com.cropguard.ai.domain.usecase.settings.SetOfflineModeUseCase
import com.cropguard.ai.domain.usecase.settings.ObserveHighQualityScansUseCase
import com.cropguard.ai.domain.usecase.settings.SetHighQualityScansUseCase
import com.cropguard.ai.domain.usecase.auth.DeleteAccountUseCase
import com.cropguard.ai.domain.usecase.auth.SignInWithGoogleUseCase
import com.cropguard.ai.domain.usecase.auth.SignInAnonymouslyUseCase
import com.cropguard.ai.domain.usecase.auth.ObserveAuthStateUseCase
import com.cropguard.ai.domain.usecase.history.GetDetectionsByIdsUseCase
import com.cropguard.ai.domain.usecase.field.ObserveFieldsUseCase
import com.cropguard.ai.domain.usecase.field.AddFieldUseCase
import com.cropguard.ai.domain.usecase.field.DeleteFieldUseCase
import com.cropguard.ai.domain.usecase.treatment.ObserveTreatmentCompletionsUseCase
import com.cropguard.ai.domain.usecase.treatment.SetTreatmentCompletedUseCase
import com.cropguard.ai.domain.usecase.community.ToggleLikeUseCase
import com.cropguard.ai.domain.usecase.community.ReportPostUseCase
import com.cropguard.ai.domain.usecase.history.GetStatsSummaryUseCase
import com.cropguard.ai.domain.usecase.achievements.CheckAndUnlockAchievementUseCase
import com.cropguard.ai.domain.usecase.achievements.ObserveAchievementsUseCase
import com.cropguard.ai.domain.usecase.achievements.SeedAchievementsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides @Singleton fun provideLoginUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = LoginUseCase(repo)
    @Provides @Singleton fun provideRegisterUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = RegisterUseCase(repo)
    @Provides @Singleton fun provideLogoutUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = LogoutUseCase(repo)
    @Provides @Singleton fun provideRequestPasswordResetUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = RequestPasswordResetUseCase(repo)
    @Provides @Singleton fun provideVerifyResetCodeUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = VerifyResetCodeUseCase(repo)
    @Provides @Singleton fun provideResetPasswordUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = ResetPasswordUseCase(repo)
    @Provides @Singleton fun provideCheckSessionTimeoutUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = CheckSessionTimeoutUseCase(repo)
    @Provides @Singleton fun provideMarkSessionActiveUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = MarkSessionActiveUseCase(repo)
    @Provides @Singleton fun provideGetOnboardingCompletedUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = GetOnboardingCompletedUseCase(repo)
    @Provides @Singleton fun provideSetOnboardingCompletedUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = SetOnboardingCompletedUseCase(repo)
    @Provides @Singleton fun provideGetSettingsUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = GetSettingsUseCase(repo)
    @Provides @Singleton fun provideUpdateNotificationSettingsUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = UpdateNotificationSettingsUseCase(repo)
    @Provides @Singleton fun provideUpdateLanguageUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = UpdateLanguageUseCase(repo)
    @Provides @Singleton fun provideUpdateDarkModeUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = UpdateDarkModeUseCase(repo)
    @Provides @Singleton fun provideAnalyzeImageQualityUseCase() = AnalyzeImageQualityUseCase()
    @Provides @Singleton fun provideClassifyCropImageUseCase(
        repo: com.cropguard.ai.domain.repository.ScanRepository,
        modelConfigRepository: ModelConfigRepository
    ) = ClassifyCropImageUseCase(repo, modelConfigRepository)
    @Provides @Singleton fun provideSaveScanResultUseCase(repo: com.cropguard.ai.domain.repository.ScanRepository) = SaveScanResultUseCase(repo)
    @Provides @Singleton fun provideGetScanHistoryUseCase(repo: com.cropguard.ai.domain.repository.ScanRepository) = GetScanHistoryUseCase(repo)
    @Provides @Singleton fun provideGetScanByIdUseCase(repo: com.cropguard.ai.domain.repository.ScanRepository) = GetScanByIdUseCase(repo)
    @Provides @Singleton fun provideExportScanReportPdfUseCase(exporter: com.cropguard.ai.util.pdf.ScanReportPdfExporter) = ExportScanReportPdfUseCase(exporter)
    @Provides @Singleton fun provideDeleteScanUseCase(repo: com.cropguard.ai.domain.repository.ScanRepository) = DeleteScanUseCase(repo)
    @Provides @Singleton fun provideGetDiseaseInfoUseCase(repo: com.cropguard.ai.domain.repository.DiseaseInfoRepository) = GetDiseaseInfoUseCase(repo)
    @Provides @Singleton fun provideSaveScanImageUseCase(@ApplicationContext context: android.content.Context) = SaveScanImageUseCase(context)
    @Provides @Singleton fun provideSyncPendingScansUseCase(repo: com.cropguard.ai.domain.repository.ScanRepository) = SyncPendingScansUseCase(repo)
    @Provides @Singleton fun provideGetTipsUseCase(repo: com.cropguard.ai.domain.repository.MetaRepository) = GetTipsUseCase(repo)
    @Provides @Singleton fun provideGetModelVersionUseCase(repo: com.cropguard.ai.domain.repository.MetaRepository) = GetModelVersionUseCase(repo)
    @Provides @Singleton fun provideClearCacheUseCase(@ApplicationContext context: android.content.Context) = ClearCacheUseCase(context)
    @Provides @Singleton fun provideGetUserProfileUseCase(repo: com.cropguard.ai.domain.repository.UserRepository) = GetUserProfileUseCase(repo)
    @Provides @Singleton fun provideUpdateUserProfileUseCase(
        userRepo: com.cropguard.ai.domain.repository.UserRepository,
        authRepo: com.cropguard.ai.domain.repository.AuthRepository
    ) = UpdateUserProfileUseCase(userRepo, authRepo)
    @Provides @Singleton fun provideGetUserStatsUseCase(repo: com.cropguard.ai.domain.repository.UserRepository) = GetUserStatsUseCase(repo)
    @Provides @Singleton fun provideObserveNetworkConnectivityUseCase(repo: com.cropguard.ai.domain.repository.ConnectivityRepository) = ObserveNetworkConnectivityUseCase(repo)
    @Provides @Singleton fun provideIncrementScanCountUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = IncrementScanCountUseCase(repo)
    @Provides @Singleton fun provideShouldPromptReviewUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = ShouldPromptReviewUseCase(repo)
    @Provides @Singleton fun provideGetDetectionByIdUseCase(repo: com.cropguard.ai.domain.repository.DetectionRepository) =
        com.cropguard.ai.domain.usecase.history.GetDetectionByIdUseCase(repo)

    @Provides @Singleton fun provideObserveLargeTextModeUseCase(repo: com.cropguard.ai.data.repository.PreferencesRepository) = ObserveLargeTextModeUseCase(repo)
    @Provides @Singleton fun provideSetLargeTextModeUseCase(repo: com.cropguard.ai.data.repository.PreferencesRepository) = SetLargeTextModeUseCase(repo)
    @Provides @Singleton fun provideObserveShowConfidenceUseCase(repo: com.cropguard.ai.data.repository.PreferencesRepository) = ObserveShowConfidenceUseCase(repo)
    @Provides @Singleton fun provideSetShowConfidenceUseCase(repo: com.cropguard.ai.data.repository.PreferencesRepository) = SetShowConfidenceUseCase(repo)
    @Provides @Singleton fun provideObserveOfflineModeUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = ObserveOfflineModeUseCase(repo)
    @Provides @Singleton fun provideSetOfflineModeUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = SetOfflineModeUseCase(repo)
    @Provides @Singleton fun provideObserveHighQualityScansUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = ObserveHighQualityScansUseCase(repo)
    @Provides @Singleton fun provideSetHighQualityScansUseCase(repo: com.cropguard.ai.domain.repository.SettingsRepository) = SetHighQualityScansUseCase(repo)
    
    @Provides @Singleton fun provideDeleteAccountUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = DeleteAccountUseCase(repo)
    @Provides @Singleton fun provideSignInWithGoogleUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = SignInWithGoogleUseCase(repo)
    @Provides @Singleton fun provideSignInAnonymouslyUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = SignInAnonymouslyUseCase(repo)
    @Provides @Singleton fun provideObserveAuthStateUseCase(repo: com.cropguard.ai.domain.repository.AuthRepository) = ObserveAuthStateUseCase(repo)
    
    @Provides @Singleton fun provideGetDetectionsByIdsUseCase(repo: com.cropguard.ai.domain.repository.DetectionRepository) = GetDetectionsByIdsUseCase(repo)
    
    @Provides @Singleton fun provideObserveFieldsUseCase(repo: com.cropguard.ai.domain.repository.FieldRepository) = ObserveFieldsUseCase(repo)
    @Provides @Singleton fun provideAddFieldUseCase(repo: com.cropguard.ai.domain.repository.FieldRepository) = AddFieldUseCase(repo)
    @Provides @Singleton fun provideDeleteFieldUseCase(repo: com.cropguard.ai.domain.repository.FieldRepository) = DeleteFieldUseCase(repo)
    
    @Provides @Singleton fun provideObserveTreatmentCompletionsUseCase(repo: com.cropguard.ai.domain.repository.TreatmentCompletionRepository) = ObserveTreatmentCompletionsUseCase(repo)
    @Provides @Singleton fun provideSetTreatmentCompletedUseCase(repo: com.cropguard.ai.domain.repository.TreatmentCompletionRepository) = SetTreatmentCompletedUseCase(repo)
    
    @Provides @Singleton fun provideToggleLikeUseCase(repo: com.cropguard.ai.domain.repository.CommunityRepository) = ToggleLikeUseCase(repo)
    @Provides @Singleton fun provideReportPostUseCase(repo: com.cropguard.ai.domain.repository.CommunityRepository) = ReportPostUseCase(repo)
    
    @Provides @Singleton fun provideGetStatsSummaryUseCase(repo: com.cropguard.ai.domain.repository.DetectionRepository) = GetStatsSummaryUseCase(repo)
    @Provides @Singleton fun provideCheckAndUnlockAchievementUseCase(repo: com.cropguard.ai.domain.repository.AchievementRepository) = CheckAndUnlockAchievementUseCase(repo)
    @Provides @Singleton fun provideObserveAchievementsUseCase(repo: com.cropguard.ai.domain.repository.AchievementRepository) = ObserveAchievementsUseCase(repo)
    @Provides @Singleton fun provideSeedAchievementsUseCase(repo: com.cropguard.ai.domain.repository.AchievementRepository) = SeedAchievementsUseCase(repo)
}
