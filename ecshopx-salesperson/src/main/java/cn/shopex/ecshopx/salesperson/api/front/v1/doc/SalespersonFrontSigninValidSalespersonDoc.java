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
 * 仅 OpenAPI 文档；签到校验成功时返回的**导购员对象**（salesperson front
 * SalespersonSigninValidService.buildSigninSuccess → SalespersonSigninDetailReadService.getDetailForSigninPoll）。
 *
 * <p>键集与「更新导购敏感信息」回读行一致（23 键）+ shop_ids / distributor_ids / distributor_id
 * + 条件 store_type，上限 **27 键**；**created_time 为 Unix 秒数值**、shop_id null → 空串。
 *
 * <p>**导购查无（type=shopping_guide 且 is_valid=true）时该字段为空数组 []**。
 */
@Schema(
		name = "SalespersonFrontSigninValidSalesperson",
		description = "签到校验返回的导购员对象（上限 27 键；查无为 []）")
public class SalespersonFrontSigninValidSalespersonDoc {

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

	@Schema(description = "头像", example = "https://cdn.example.com/a.jpg")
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

	@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
	public Long updated;

	@Schema(description = "企微明文 userid", example = "zhangsan")
	public String work_clear_userid;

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

	@Schema(
		description = "**条件键**：门店归属类型（关联行中出现过 shop/distributor 才写；按 shop_id ASC 最后一次命中生效）",
		example = "distributor",
		allowableValues = {"shop", "distributor"})
	public String store_type;
}
