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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增店铺导购员返回行（buildResponseMap，恒 22 键）。
 * name/mobile **解密明文**；salesperson_id/company_id/user_id/shop_id 为**字符串**；role 转 int（LeadingNumberParser，越界钳制）；
 * salesperson_type 恒 shopping_guide；is_valid 恒字符串 true；number 恒空串；created_time=created（Unix 秒 Long）。
 */
@Schema(name = "SalespersonDistributorAddRow")
public class SalespersonDistributorAddRowDoc {

	@Schema(description = "导购员 ID（**字符串**，insert 回填）", example = "12")
	public String salesperson_id;

	@Schema(description = "姓名（解密明文）", example = "李四")
	public String name;

	@Schema(description = "手机号（解密明文）", example = "13900139000")
	public String mobile;

	@Schema(description = "创建时间（Unix 秒；created_time 非法回退 created）", example = "1764892800")
	public Long created_time;

	@Schema(description = "人员类型（恒 shopping_guide）", example = "shopping_guide")
	public String salesperson_type;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "会员用户 ID（**字符串**）", example = "1001")
	public String user_id;

	@Schema(description = "下级数（缺省 0）", example = "0")
	public Integer child_count;

	@Schema(description = "有效标记（恒字符串 true）", example = "true")
	public String is_valid;

	@Schema(description = "店铺 ID（**字符串**）", example = "5")
	public String shop_id;

	@Schema(description = "店铺名（新增未设置 → null）", example = "null")
	public String shop_name;

	@Schema(description = "工号（恒空串）", example = "")
	public String number;

	@Schema(description = "好友数（缺省 0）", example = "0")
	public Integer friend_count;

	@Schema(description = "头像 URL（新增 null）", example = "null")
	public String avatar;

	@Schema(description = "企微 work_userid（新增 null）", example = "null")
	public String work_userid;

	@Schema(description = "企微配置 ID（新增 null）", example = "null")
	public String work_configid;

	@Schema(description = "企微二维码配置 ID（新增 null）", example = "null")
	public String work_qrcode_configid;

	@Schema(description = "角色（**int**，LeadingNumberParser 解析越界钳制；缺省 0）", example = "1")
	public Integer role;

	@Schema(description = "职务（缺省空串）", example = "")
	public String salesperson_job;

	@Schema(description = "在职状态（缺省 1；LeadingNumberParser 宽松解析）", example = "1")
	public Integer employee_status;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Long updated;
}
