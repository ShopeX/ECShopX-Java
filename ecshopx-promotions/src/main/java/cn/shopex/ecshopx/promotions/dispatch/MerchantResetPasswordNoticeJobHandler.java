/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.promotions.dispatch;

import cn.shopex.ecshopx.common.dispatch.DispatchHandler;
import cn.shopex.ecshopx.common.dispatch.MerchantPasswordNoticeCredentialStore;
import cn.shopex.ecshopx.companys.service.operator.sms.CompanySceneSmsSendPort;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MerchantResetPasswordNoticeJobHandler implements DispatchHandler {

	private static final Logger log = LoggerFactory.getLogger(MerchantResetPasswordNoticeJobHandler.class);

	private final CompanySceneSmsSendPort companySceneSmsSendPort;
	private final MerchantPasswordNoticeCredentialStore credentialStore;

	public MerchantResetPasswordNoticeJobHandler(
			CompanySceneSmsSendPort companySceneSmsSendPort,
			MerchantPasswordNoticeCredentialStore credentialStore) {
		this.companySceneSmsSendPort = companySceneSmsSendPort;
		this.credentialStore = credentialStore;
	}

	@Override
	public void handle(Map<String, Object> payload) {
		long companyId = extractCompanyId(payload.get("company_id"));
		String mobile = payload.get("mobile") == null ? "" : String.valueOf(payload.get("mobile"));
		String token = payload.get("token") == null ? "" : String.valueOf(payload.get("token")).trim();
		Optional<String> passwordOpt = credentialStore.consume(token);
		if (passwordOpt.isEmpty()) {
			log.warn(
					"merchant_reset_password_notice skipped: credential missing/expired companyId={} mobileTail={}",
					companyId,
					maskTail(mobile));
			return;
		}
		try {
			companySceneSmsSendPort.sendSceneTemplatedSms(
					companyId,
					mobile,
					"merchant_reset_password_notice",
					Map.of("password", passwordOpt.get()));
		} catch (RuntimeException e) {
			log.warn(
					"merchant_reset_password_notice failed companyId={} mobileTail={}",
					companyId,
					maskTail(mobile),
					e);
		}
	}

	private static long extractCompanyId(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(raw).trim());
	}

	private static String maskTail(String mobile) {
		if (mobile == null || mobile.length() < 4) {
			return "****";
		}
		return "****" + mobile.substring(mobile.length() - 4);
	}
}
