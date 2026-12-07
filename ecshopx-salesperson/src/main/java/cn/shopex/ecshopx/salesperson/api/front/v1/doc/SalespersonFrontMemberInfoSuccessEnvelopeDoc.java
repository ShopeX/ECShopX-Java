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
 * 仅 OpenAPI 文档；会员端导购员信息成功信封（salesperson front
 * SalespersonController.getSalespersonInfo → MemberH5SalespersonInfoService.getSalespersonInfo）。
 *
 * <p>**外层不是标准 ApiResult**：控制器返回 {@code Map.of("data", data)} ——
 * **只有 data 一个键，没有 code/msg**。
 *
 * <p>data 键数随分支变化：
 * <ul>
 *   <li>**未绑定导购**（work_wechat_rel 无 is_bind=true 行，或 salesperson_id 为空）→ **只有 is_show=0 一键**；</li>
 *   <li>已绑定但导购查无（type=shopping_guide 且 is_valid=true）→ is_show + distributor([]) + is_friend，**3 键**；</li>
 *   <li>正常 → 上述 3 键 + 导购详情 25 键 + 条件 store_type/store_name/shop_code。</li>
 * </ul>
 *
 * <p>{@code is_show} = distributor 非空 ? 1 : 0；{@code is_friend} 取绑定关系 is_friend（1/0）。
 *
 * <p>**distributor_id 无门店时为布尔 false**（不是 null/0），有时为**字符串**；
 * distributor 为店铺行对象（DistributorRowMaps.toApiRow 73 键）或 **空数组 []**。
 *
 * <p>副作用：无（只读 SELECT；name/mobile 解密后输出）。
 */
@Schema(
		name = "SalespersonFrontMemberInfoSuccessEnvelope",
		description = "会员端导购员信息（**外层只有 data，无 code/msg**；未绑定时 data 只有 is_show=0）")
public class SalespersonFrontMemberInfoSuccessEnvelopeDoc {

	@Schema(description = "导购员信息（键数随绑定/查得情况变化）")
	public SalespersonFrontMemberInfoDataDoc data;

	@Schema(
			name = "SalespersonFrontMemberInfoData",
			description = "导购员信息：未绑定仅 is_show；已绑定含 distributor/is_friend 与导购详情字段")
	public static class SalespersonFrontMemberInfoDataDoc {

		@Schema(
				description = "是否展示导购卡片（**恒在**）：distributor 非空 → 1，否则 0；未绑定导购时恒 0",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer is_show;

		@Schema(
				description = "**条件键（已绑定才出现）**：是否好友（work_wechat_rel.is_friend → 1/0）",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer is_friend;

		@Schema(
				description = "**条件键（已绑定才出现）**：所属店铺 —— distributor_id 有效且公司可解析时为店铺行对象"
						+ "（键集见 DistributionAdminListRow 的 toApiRow 73 基础键），否则为 **空数组 []**",
				oneOf = {
					cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc.class,
					List.class
				})
		public Object distributor;

		@Schema(description = "导购员 ID（**字符串**）", example = "301")
		public String salesperson_id;

		@Schema(description = "姓名（**DB 密文解密后输出**；null → 空串）", example = "张导购")
		public String name;

		@Schema(description = "手机号（**DB 密文解密后输出**；null → 空串）", example = "13800000000")
		public String mobile;

		@Schema(
				description = "创建时间文本（DB created_time 非空则原样；否则由 created 按 yyyy-MM-dd HH:mm:ss 渲染；都无 → null）",
				example = "2026-12-01 10:00:00",
				nullable = true)
		public String created_time;

		@Schema(description = "导购类型（**查询已限定 shopping_guide**）", example = "shopping_guide")
		public String salesperson_type;

		@Schema(description = "公司 ID（**字符串**）", example = "38")
		public String company_id;

		@Schema(description = "关联会员用户 ID（**字符串**）", example = "102")
		public String user_id;

		@Schema(description = "下级数量（null → 0）", example = "0")
		public Integer child_count;

		@Schema(description = "是否有效（**字符串**；查询已限定 \"true\"）", example = "true")
		public String is_valid;

		@Schema(description = "门店 ID（**字符串**；无有效值 → null）", example = "12", nullable = true)
		public String shop_id;

		@Schema(description = "门店名（导购主表值，可 null）", example = "示例门店", nullable = true)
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
				description = "**条件键**：门店归属类型（关联行中出现过 shop/distributor 才写；"
						+ "**按 shop_id ASC 遍历，最后一次命中生效**）",
				example = "distributor",
				allowableValues = {"shop", "distributor"})
		public String store_type;

		@Schema(description = "关联门店 ID 数组（store_type=shop 的 shop_id，shop_id ASC；无 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "关联门店 ID 数组"),
				schema = @Schema(type = "integer", format = "int64", implementation = Long.class))
		public List<Long> shop_ids;

		@Schema(description = "关联店铺 ID 数组（store_type=distributor 的 shop_id，shop_id ASC；无 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "关联店铺 ID 数组"),
				schema = @Schema(type = "integer", format = "int64", implementation = Long.class))
		public List<Long> distributor_ids;

		@Schema(
				description = "首个关联店铺 ID：**有则为字符串**，**无则为布尔 false**（不是 null/0）",
				oneOf = {String.class, Boolean.class},
				example = "12")
		public Object distributor_id;

		@Schema(
				description = "**条件键（存在关联店铺时出现）**：店铺名（取 easylist 首个匹配行 name；无匹配 → 空串）",
				example = "示例店铺")
		public String store_name;

		@Schema(
				description = "**条件键（存在关联店铺时出现）**：店铺编码（取 easylist 首个匹配行 shop_code；无匹配 → 空串）",
				example = "SH001")
		public String shop_code;
	}
}