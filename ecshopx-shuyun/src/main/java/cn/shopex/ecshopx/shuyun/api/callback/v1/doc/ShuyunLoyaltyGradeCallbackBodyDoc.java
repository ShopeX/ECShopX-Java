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
 * 仅 OpenAPI 文档；数云会员等级变更回调请求体（**原始 JSON body**，控制器自行读 inputStream）。
 *
 * <p>顶层必须是 JSON 对象（数组/非法 JSON → 40001 INVALID_JSON）。
 * 租户识别顺序：**query appId → body appId → body platCode（或 limitShops[].platCode）**。
 *
 * <p>业务字段：id 必须是纯数字会员 ID；grade 缺失时回落 gradeId；
 * 数字 grade 先按 membercard_grade.promotion_condition.total_consumption 匹配，再回落 external_id；
 * 非数字 grade 只按 external_id 匹配。
 *
 * <p>**整个 raw body 参与验签**（callback-sign-include-body 默认 true）。
 */
@Schema(
		name = "ShuyunLoyaltyGradeCallbackBody",
		description = "数云等级变更回调 JSON（id + grade/gradeId；appId/platCode 用于定位租户）")
public class ShuyunLoyaltyGradeCallbackBodyDoc {

	@Schema(
			description = "数云应用 ID（**租户识别第二优先级**，query appId 优先）",
			example = "sy-app-001")
	public String appId;

	@Schema(
			description = "平台编码（appId 缺失时按启用配置匹配；**匹配到多条 → 40307 AMBIGUOUS_PLAT_CODE**）",
			example = "TMALL")
	public String platCode;

	@Schema(
			description = "限定门店列表（顶层无 platCode 时取**首个非空** limitShops[].platCode）",
			example = "[{\"platCode\":\"TMALL\",\"shopCode\":\"S001\"}]")
	public List<Map<String, Object>> limitShops;

	@Schema(
			description = "会员 ID（**必填，纯数字**；映射 members.user_id；否则 42201 id (user_id) required）",
			example = "102")
	public Object id;

	@Schema(
			description = "等级标识（**必填**；数字先匹配 total_consumption 再回落 external_id，非数字只匹配 external_id；"
					+ "匹配不到 → 42201 GRADE_NOT_MAPPED）",
			example = "2")
	public Object grade;

	@Schema(description = "等级标识备用键（**仅 grade 缺失时使用**）", example = "GOLD")
	public Object gradeId;
}