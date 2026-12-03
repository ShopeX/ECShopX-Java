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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑会员签到活动乐观锁冲突信封（**真实 HTTP 409**）：
 * ConflictException → GlobalExceptionHandler.handleConflict → dingoStyleErrorHttp →
 * HTTP 409 + {"data":{message,status_code:409}}（无 code 键）。
 * 触发：body config_version 与 DB 当前值不等 / 带版本 WHERE 的 UPDATE 影响 0 行（并发修改）。
 */
@Schema(name = "PromotionsMemberSigninActivityUpdateConflictEnvelope")
public class PromotionsMemberSigninActivityUpdateConflictEnvelopeDoc {

	@Schema(description = "冲突详情")
	public PromotionsMemberSigninActivityUpdateConflictDataDoc data;

	@Schema(name = "PromotionsMemberSigninActivityUpdateConflictData")
	public static class PromotionsMemberSigninActivityUpdateConflictDataDoc {

		@Schema(description = "冲突文案（本地化 promotions.member_signin.config_version_conflict）：活动配置已被他人修改，请刷新后重试",
				example = "活动配置已被他人修改，请刷新后重试")
		public String message;

		@Schema(description = "状态码，固定 409（**HTTP 亦为 409**）", example = "409")
		public Integer status_code;
	}
}