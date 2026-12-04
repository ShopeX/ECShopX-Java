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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；体测会员行（恒 12 固定键 + **动态字段键**：form_data 中 key_index 宽松 true 的 field_name → field_value 字符串）。
 * **mobile/username 为 DB 加密存储原样（本服务未解密）**；查无 → 空串。
 * 动态键证据：UserDailyRecordAllUserListService 遍历 form_data（field_name/field_title/field_value/key_index，见体测表单配置端点）。
 */
@Schema(name = "SelfservicePhysicalAllUserRow")
public class SelfservicePhysicalAllUserRowDoc {

	@Schema(description = "记录 ID（该会员最近一次）", example = "10")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户 ID", example = "1001")
	public Long user_id;

	@Schema(description = "记录日期（Unix 秒）", example = "1764892800")
	public Integer record_date;

	@Schema(description = "门店 ID（可 null）", example = "5")
	public Long shop_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;

	@Schema(description = "操作员 ID（可 null）", example = "0")
	public Long operator_id;

	@Schema(description = "操作员名（可 null）", example = "null")
	public String operator;

	@Schema(description = "模板 ID（体测配置 temp_id）", example = "2")
	public Long temp_id;

	@Schema(description = "手机号（**DB 加密原样，未解密**；查无 → 空串）", example = "")
	public String mobile;

	@Schema(description = "会员名（**DB 加密原样，未解密**；查无 → 空串）", example = "")
	public String username;

	@Schema(description = "【动态键】身高（示例：form_data field_name=height 且 key_index 宽松 true 时出现；值为字符串）", example = "175")
	public String height;

	@Schema(description = "【动态键】体重（同上，field_name=weight）", example = "70")
	public String weight;
}
