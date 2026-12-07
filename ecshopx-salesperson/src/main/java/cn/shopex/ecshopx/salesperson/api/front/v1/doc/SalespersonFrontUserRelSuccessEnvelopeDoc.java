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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；用户与导购员关系成功信封（salesperson front
 * SalespersonController.userSalespersonRelationship → UserSalespersonRelationshipReadService
 * + SalespersonGetInfoService.getSalespersonDetailForUserSalespersonRelationship）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", data)} —— **只有 data，无 code/msg**。
 *
 * <p>**data 键数随分支变化**：
 * <ul>
 *   <li>恒有 is_friend / is_bind（**数值 0/1**，无关系行时都是 0）与 bound（布尔）；</li>
 *   <li>导购行存在 → 追加详情 23 键 + shop_ids/distributor_ids/distributor_id + 条件 store_type/store_name/shop_code；</li>
 *   <li>**bound=true 且绑定行 salesperson_id 非 null → 追加 bound_salesperson**。</li>
 * </ul>
 * 上限 **33 键**；导购查无（默认 salesperson_id=0）时只有 **3 键**。
 *
 * <p>**本端点查导购不过滤 salesperson_type / is_valid**（与免登/详情端点不同）。
 *
 * <p>副作用：无（只读 SELECT；name/mobile 解密后输出）。
 */
@Schema(
		name = "SalespersonFrontUserRelSuccessEnvelope",
		description = "用户与导购员关系成功信封（**外层只有 data**；上限 33 键，导购查无时 3 键）")
public class SalespersonFrontUserRelSuccessEnvelopeDoc {

	@Schema(description = "关系与导购信息")
	public SalespersonFrontUserRelDataDoc data;

	@Schema(name = "SalespersonFrontUserRelData", description = "用户与导购员关系数据（上限 33 键）")
	public static class SalespersonFrontUserRelDataDoc {

		@Schema(description = "是否好友（**数值 0/1**；无关系行 → 0）", example = "1", allowableValues = {"0", "1"})
		public Integer is_friend;

		@Schema(description = "是否已绑定该导购（**数值 0/1**；无关系行 → 0）", example = "1", allowableValues = {"0", "1"})
		public Integer is_bind;

		@Schema(description = "导购员 ID（**字符串**）", example = "301")
		public String salesperson_id;

		@Schema(description = "姓名（**解密后输出**；null → 空串）", example = "张导购")
		public String name;

		@Schema(description = "手机号（**解密后输出**；null → 空串）", example = "13800000000")
		public String mobile;

		@Schema(
				description = "创建时间文本（DB created_time 非空则原样；否则由 created 按 yyyy-MM-dd HH:mm:ss 渲染；都无 → null）",
				example = "2026-12-01 10:00:00",
				nullable = true)
		public String created_time;

		@Schema(description = "导购类型（**本端点不过滤**；null → 空串）", example = "shopping_guide")
		public String salesperson_type;

		@Schema(description = "公司 ID（**字符串**）", example = "38")
		public String company_id;

		@Schema(description = "关联会员用户 ID（**字符串**）", example = "102")
		public String user_id;

		@Schema(description = "下级数量（null → 0）", example = "0")
		public Integer child_count;

		@Schema(description = "是否有效（**字符串**；**本端点不过滤**）", example = "true")
		public String is_valid;

		@Schema(description = "门店 ID（**字符串**；无有效值 → null）", example = "12", nullable = true)
		public String shop_id;

		@Schema(description = "门店名（可 null）", example = "示例门店", nullable = true)
		public String shop_name;

		@Schema(description = "工号（null → 空串）", example = "S001")
		public String number;

		@Schema(description = "好友数（null → 0）", example = "12")
		public Integer friend_count;

		@Schema(description = "头像", example = "https://cdn.example.com/a.jpg")
		public String avatar;

		@Schema(description = "企微 userid", example = "zhangsan")
		public String work_userid;

		@Schema(description = "企微联系我配置 ID", example = "cfg1")
		public String work_configid;

		@Schema(description = "企微二维码配置 ID", example = "qr1")
		public String work_qrcode_configid;

		@Schema(description = "角色（null → 空串）", example = "guide")
		public String role;

		@Schema(description = "职务（null → 空串）", example = "高级导购")
		public String salesperson_job;

		@Schema(description = "在职状态（null → 0）", example = "1")
		public Integer employee_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764806400")
		public Long updated;

		@Schema(description = "企微明文 userid", example = "zhangsan")
		public String work_clear_userid;

		@Schema(
				description = "**条件键**：门店归属类型（按 shop_id ASC 最后一次命中生效）",
				example = "distributor",
				allowableValues = {"shop", "distributor"})
		public String store_type;

		@Schema(description = "关联门店 ID 数组（store_type=shop；无 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "关联门店 ID 数组"),
				schema = @Schema(type = "integer", format = "int64", implementation = Long.class))
		public List<Long> shop_ids;

		@Schema(description = "关联店铺 ID 数组（store_type=distributor；无 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "关联店铺 ID 数组"),
				schema = @Schema(type = "integer", format = "int64", implementation = Long.class))
		public List<Long> distributor_ids;

		@Schema(
				description = "首个关联店铺 ID：**有则为字符串**，**无则为布尔 false**",
				oneOf = {String.class, Boolean.class},
				example = "12")
		public Object distributor_id;

		@Schema(description = "**条件键（存在关联店铺时出现）**：店铺名（无匹配 → 空串）", example = "示例店铺")
		public String store_name;

		@Schema(description = "**条件键（存在关联店铺时出现）**：店铺编码（无匹配 → 空串）", example = "SH001")
		public String shop_code;

		@Schema(description = "**恒在**：当前会员是否已绑定任意导购（is_bind=true 的关系行存在）", example = "true")
		public Boolean bound;

		@Schema(
				description = "**条件键（bound=true 且绑定行 salesperson_id 非 null）**：已绑定的导购 ID（**数值**）",
				example = "301")
		public Long bound_salesperson;
	}
}