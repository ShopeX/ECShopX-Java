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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新导购敏感信息成功信封（salesperson front
 * SalespersonController.updateBaInfo → SalespersonBaInfoUpdateService.updateBaInfo）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", data)} —— **只有 data，无 code/msg**。
 *
 * <p>data 恒 **23 键**（导购主表回读行）。**与「获取导购员信息」的同名字段有两处口径差异**：
 * <ul>
 *   <li>{@code created_time} 在本端点是 **Unix 秒数值**（created_time 串可解析为 long 则用之，否则取 created，都无 → 0），
 *       而 GET 详情端点是**日期文本**；</li>
 *   <li>{@code shop_id} 在本端点 **null → 空串**，GET 详情端点无有效值 → null。</li>
 * </ul>
 *
 * <p>**副作用**：avatar / mobile 键存在时 UPDATE shop_salesperson（mobile 加密）+ updated；
 * 仅 qrcode 有值时**不写库**，直接回读返回。
 */
@Schema(
		name = "SalespersonFrontBaInfoUpdateSuccessEnvelope",
		description = "更新导购敏感信息成功信封（**外层只有 data**；data 恒 23 键回读行）")
public class SalespersonFrontBaInfoUpdateSuccessEnvelopeDoc {

	@Schema(description = "更新后（或未写库时的当前）导购行")
	public SalespersonFrontBaInfoUpdateDataDoc data;

	@Schema(name = "SalespersonFrontBaInfoUpdateData", description = "导购主表回读行（23 键）")
	public static class SalespersonFrontBaInfoUpdateDataDoc {

		@Schema(description = "导购员 ID（**字符串**）", example = "301")
		public String salesperson_id;

		@Schema(description = "姓名（**解密后输出**；null → 空串）", example = "张导购")
		public String name;

		@Schema(description = "手机号（**解密后输出**；null → 空串）", example = "13800000000")
		public String mobile;

		@Schema(
				description = "创建时间（**Unix 秒数值**：created_time 串可解析为 long 则用之，否则取 created，都无 → 0）",
				example = "1764806400")
		public Long created_time;

		@Schema(description = "导购类型（null → 空串）", example = "admin")
		public String salesperson_type;

		@Schema(description = "公司 ID（**字符串**）", example = "38")
		public String company_id;

		@Schema(description = "关联会员用户 ID（**字符串**）", example = "102")
		public String user_id;

		@Schema(description = "下级数量（null → 0）", example = "0")
		public Integer child_count;

		@Schema(description = "是否有效（**字符串**；null → 空串）", example = "true")
		public String is_valid;

		@Schema(description = "门店 ID（**字符串**；**null → 空串**）", example = "12")
		public String shop_id;

		@Schema(description = "门店名（可 null）", example = "示例门店", nullable = true)
		public String shop_name;

		@Schema(description = "工号（null → 空串）", example = "S001")
		public String number;

		@Schema(description = "好友数（null → 0）", example = "12")
		public Integer friend_count;

		@Schema(description = "头像（本次可更新字段）", example = "https://cdn.example.com/a.jpg")
		public String avatar;

		@Schema(description = "企微 userid", example = "zhangsan")
		public String work_userid;

		@Schema(description = "企微联系我配置 ID", example = "cfg1")
		public String work_configid;

		@Schema(description = "企微二维码配置 ID", example = "qr1")
		public String work_qrcode_configid;

		@Schema(description = "角色（null → 空串）", example = "1")
		public String role;

		@Schema(description = "职务（null → 空串）", example = "高级导购")
		public String salesperson_job;

		@Schema(description = "在职状态（null → 0）", example = "1")
		public Integer employee_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
		public Long created;

		@Schema(description = "更新时间（Unix 秒；**写库时刷新为当前时间**）", example = "1765123200")
		public Long updated;

		@Schema(description = "企微明文 userid", example = "zhangsan")
		public String work_clear_userid;
	}
}