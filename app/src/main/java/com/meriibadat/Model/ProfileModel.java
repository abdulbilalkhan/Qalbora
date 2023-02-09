package com.meriibadat.Model;

import com.google.gson.annotations.SerializedName;

public class ProfileModel{

	@SerializedName("profile_photo_url")
	private String profilePhotoUrl;
	@SerializedName("pincode")
	private String pincode;
	@SerializedName("mobile")
	private String mobile;
	@SerializedName("last_name")
	private String lastName;
	@SerializedName("created_at")
	private String createdAt;
	@SerializedName("email_verified_at")
	private String emailVerifiedAt;
	@SerializedName("current_team_id")
	private String currentTeamId;
	@SerializedName("account_create_otp_expired")
	private String accountCreateOtpExpired;
	@SerializedName("masjid_id")
	private String masjidId;
	@SerializedName("user_designation")
	private String userDesignation;
	@SerializedName("account_verified")
	private String accountVerified;
	@SerializedName("user_type")
	private String userType;
	@SerializedName("updated_at")
	private String updatedAt;
	@SerializedName("user_id")
	private String userId;
	@SerializedName("account_create_otp")
	private String accountCreateOtp;
	@SerializedName("account_create_otp_verified")
	private String accountCreateOtpVerified;
	@SerializedName("id")
	private String id;
	@SerializedName("profile_photo_path")
	private String profilePhotoPath;
	@SerializedName("first_name")
	private String firstName;
	@SerializedName("email")
	private String email;
	@SerializedName("status")
	private String status;
	@SerializedName("masjid")
	private MasjidModel masjidModel;

	public MasjidModel getMasjidModel() {
		return masjidModel;
	}

	public void setMasjidModel(MasjidModel masjidModel) {
		this.masjidModel = masjidModel;
	}

	public String getProfilePhotoUrl() {
		return profilePhotoUrl;
	}

	public void setProfilePhotoUrl(String profilePhotoUrl) {
		this.profilePhotoUrl = profilePhotoUrl;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

	public String getEmailVerifiedAt() {
		return emailVerifiedAt;
	}

	public void setEmailVerifiedAt(String emailVerifiedAt) {
		this.emailVerifiedAt = emailVerifiedAt;
	}

	public String getCurrentTeamId() {
		return currentTeamId;
	}

	public void setCurrentTeamId(String currentTeamId) {
		this.currentTeamId = currentTeamId;
	}

	public String getAccountCreateOtpExpired() {
		return accountCreateOtpExpired;
	}

	public void setAccountCreateOtpExpired(String accountCreateOtpExpired) {
		this.accountCreateOtpExpired = accountCreateOtpExpired;
	}

	public String getMasjidId() {
		return masjidId;
	}

	public void setMasjidId(String masjidId) {
		this.masjidId = masjidId;
	}

	public String getUserDesignation() {
		return userDesignation;
	}

	public void setUserDesignation(String userDesignation) {
		this.userDesignation = userDesignation;
	}

	public String getAccountVerified() {
		return accountVerified;
	}

	public void setAccountVerified(String accountVerified) {
		this.accountVerified = accountVerified;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(String updatedAt) {
		this.updatedAt = updatedAt;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getAccountCreateOtp() {
		return accountCreateOtp;
	}

	public void setAccountCreateOtp(String accountCreateOtp) {
		this.accountCreateOtp = accountCreateOtp;
	}

	public String getAccountCreateOtpVerified() {
		return accountCreateOtpVerified;
	}

	public void setAccountCreateOtpVerified(String accountCreateOtpVerified) {
		this.accountCreateOtpVerified = accountCreateOtpVerified;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getProfilePhotoPath() {
		return profilePhotoPath;
	}

	public void setProfilePhotoPath(String profilePhotoPath) {
		this.profilePhotoPath = profilePhotoPath;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}
