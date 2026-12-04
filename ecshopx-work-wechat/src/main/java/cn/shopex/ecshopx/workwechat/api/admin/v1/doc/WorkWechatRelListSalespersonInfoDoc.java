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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购企微关联行 salesperson_info（shop_salesperson 批量行，恒 24 键；无匹配 → []）。
 * name/mobile 解密明文；**name 与 salesman_name 同值重复键（代码原样）**；批量查询不过滤 company_id。
 */
@Schema(name = "WorkWechatRelListSalespersonInfo")
public class WorkWechatRelListSalespersonInfoDoc {

	@Schema(description = "导购 id", example = "12")
	public Long salesperson_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "门店 id（JSON 形态）", example = "5")
	public Object shop_id;

	@Schema(description = "门店名", example = "示例门店")
	public String shop_name;

	@Schema(description = "姓名（解密明文；与 salesman_name 同值重复键）", example = "王五")
	public String name;

	@Schema(description = "手机号（解密明文）", example = "13700137000")
	public String mobile;

	@Schema(description = "人员类型", example = "shopping_guide")
	public String salesperson_type;

	@Schema(description = "创建时间", example = "1767225600")
	public Object created_time;

	@Schema(description = "关联运营账号 id（null→0）", example = "1001")
	public Object user_id;

	@Schema(description = "下级数（null→0）", example = "0")
	public Object child_count;

	@Schema(description = "是否有效", example = "true")
	public Object is_valid;

	@Schema(description = "角色", example = "1")
	public Object role;

	@Schema(description = "工号", example = "")
	public Object number;

	@Schema(description = "好友数", example = "3")
	public Object friend_count;

	@Schema(description = "头像")
	public Object avatar;

	@Schema(description = "企微成员 userid", example = "WangWu")
	public String work_userid;

	@Schema(description = "企微明文 userid")
	public Object work_clear_userid;

	@Schema(description = "企微联系我配置 id")
	public Object work_configid;

	@Schema(description = "企微二维码配置 id")
	public Object work_qrcode_configid;

	@Schema(description = "职务", example = "")
	public Object salesperson_job;

	@Schema(description = "在职状态", example = "1")
	public Object employee_status;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;

	@Schema(description = "更新时间秒")
	public Object updated;

	@Schema(description = "姓名（与 name 同值重复键，代码原样）", example = "王五")
	public String salesman_name;
}
