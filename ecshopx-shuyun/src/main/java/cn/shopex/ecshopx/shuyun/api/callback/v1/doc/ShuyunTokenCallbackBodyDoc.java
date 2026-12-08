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

package cn.shopex.ecshopx.shuyun.api.callback.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；数云 Token 回调请求体（**原始 JSON**）。
 *
 * <p>**三种被接受的形状**：
 * <ul>
 *   <li>**对象数组**（主形状，本类描述其元素）；空数组 → 直接 SUCCESS</li>
 *   <li>**单个对象**：仅当**同时含 accessToken 与 authValue** 时被当作单元素数组</li>
 *   <li>其它形状 → INVALID_BODY（HTTP 200，code 400）</li>
 * </ul>
 *
 * <p>**验签阶段只看数组首个元素**的 appId/platCode（TOKEN 模式允许无租户线索的冷启动）；
 * 业务阶段则要求所有含 authValue 的元素 **appId 一致且非空**。
 *
 * <p>逐元素处理：authValue 为空的元素跳过；按 authValue 找配置（找不到时若与 appId 行的 authValue 相同则用该行，
 * 否则 UNKNOWN_AUTH_VALUE）；公司不一致 → COMPANY_MISMATCH；
 * accessToken 空串写 null（清空令牌），isOverDue 仅在字段存在时写入。
 */
@Schema(
		name = "ShuyunTokenCallbackBody",
		description = "数云 Token 回调 JSON（对象数组；单对象须同时含 accessToken 与 authValue）")
public class ShuyunTokenCallbackBodyDoc {

	@Schema(
			description = "数云应用 ID（**含 authValue 的元素必填且全数组一致**；缺失 → MISSING_APP_ID，"
					+ "不一致 → INCONSISTENT_APP_ID；也用于租户识别与审计归属）",
			example = "sy-app-001")
	public String appId;

	@Schema(
			description = "授权标识（**业务主键**；为空的元素被跳过；按此查配置，未知 → UNKNOWN_AUTH_VALUE）",
			example = "auth-001")
	public String authValue;

	@Schema(
			description = "访问令牌（**空串会清空已存令牌**，写 null）",
			example = "tk-abcdef")
	public String accessToken;

	@Schema(
			description = "是否过期（**仅当字段存在时写入**；\"1\" 表示已过期，会影响线下权益资格）",
			example = "0")
	public String isOverDue;

	@Schema(description = "平台编码（appId 缺失时用于租户识别）", example = "TMALL")
	public String platCode;

	@Schema(
			description = "限定门店（顶层无 platCode 时其 platCode 参与租户识别）",
			example = "[{\"platCode\":\"TMALL\"}]")
	public List<Map<String, Object>> limitShops;
}
