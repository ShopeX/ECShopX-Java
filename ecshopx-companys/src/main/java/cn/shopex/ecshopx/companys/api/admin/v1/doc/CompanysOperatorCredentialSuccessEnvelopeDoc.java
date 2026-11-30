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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；登陆获取证书成功信封，对应
 * {@code OperatorsController.getCredentials} → {@code ApiResult.ok(data)}。
 * data 由 {@code CompanysActivationService.getLoginToken} 全新组装（非账号行透传，不含密码哈希），
 * {@code retrieveByCredentials} 追加 menu_type，控制器移除 merchant_id/shop_ids：
 * 恒 7 键 + 条件键 distributor_ids（operator  map 中非 null 才写入；MyBatis 对 NULL 列可能整体缺键）。
 */
@Schema(name = "CompanysOperatorCredentialSuccessEnvelope")
public class CompanysOperatorCredentialSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录证书与账号摘要（CompanysOperatorCredentialData）")
	public CompanysOperatorCredentialDataDoc data;

	@Schema(name = "CompanysOperatorCredentialData")
	public static class CompanysOperatorCredentialDataDoc {

		@Schema(
				description =
						"登录证书（id）：CompanysActivationCipher.encryptUserPayload(operatorId, SESSION_TOKEN, nowSec) "
								+ "产出的 Base64 串（随机 md5 成对 XOR），服务端可解密还原 operator_id/token/time",
				example = "MGRhMmY5YzE4ZTdiNjQzMg==")
		public String id;

		@Schema(description = "租户 ID（账号行 company_id）", example = "9001")
		public Long company_id;

		@Schema(description = "手机号（账号行 mobile 字符串化）", example = "13100000000")
		public String mobile;

		@Schema(description = "账号类型（admin / staff / distributor / dealer / merchant / supplier 等）", example = "staff")
		public String operator_type;

		@Schema(description = "是否微信授权方（公司 authorizer_appid 非空）", example = "false")
		public Boolean is_authorizer;

		@Schema(
				description =
						"实际登录类型（入参 logintype；shuyunadmin 分支被网关角色改写为 admin/staff）",
				example = "staff")
		public String logintype;

		@Schema(
				description =
						"公司产品模式（账号行 menu_type；缺省回落 common.product-model 配置，默认 platform）",
				example = "platform")
		public String menu_type;

		@Schema(
				description =
						"店铺 ID 列表（条件键：账号行 distributor_ids 非 null 才出现；原始 JSON 数组字符串透传，未解析）",
				example = "[]")
		public String distributor_ids;
	}
}