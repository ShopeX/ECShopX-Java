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
 * 仅 OpenAPI 文档；同步成员到导购结果行（buildMobileFindDataMap，恒 23 键；name/mobile 解密明文；salesperson_id/company_id/user_id 字符串化）。
 */
@Schema(name = "WorkWechatSyncSalespersonRow")
public class WorkWechatSyncSalespersonRowDoc {

	@Schema(description = "导购 id（字符串化）", example = "12")
	public Object salesperson_id;

	@Schema(description = "姓名（解密明文）", example = "王五")
	public Object name;

	@Schema(description = "手机号（解密明文）", example = "13700137000")
	public Object mobile;

	@Schema(description = "创建时间秒（created_time 优先否则 created）", example = "1767225600")
	public Object created_time;

	@Schema(description = "人员类型（恒 shopping_guide）", example = "shopping_guide")
	public Object salesperson_type;

	@Schema(description = "公司 id（字符串化）", example = "1")
	public Object company_id;

	@Schema(description = "关联运营账号 id（字符串化）", example = "0")
	public Object user_id;

	@Schema(description = "下级数（null→0）", example = "0")
	public Object child_count;

	@Schema(description = "是否有效（status=2 → delete，否则 true）", example = "true")
	public Object is_valid;

	@Schema(description = "店铺 id", example = "5")
	public Object shop_id;

	@Schema(description = "店铺名", example = "示例门店")
	public Object shop_name;

	@Schema(description = "工号（null→空串）", example = "")
	public Object number;

	@Schema(description = "好友数（null→0）", example = "0")
	public Object friend_count;

	@Schema(description = "头像")
	public Object avatar;

	@Schema(description = "企微成员 userid", example = "WangWu")
	public Object work_userid;

	@Schema(description = "企微联系我配置 id")
	public Object work_configid;

	@Schema(description = "企微二维码配置 id")
	public Object work_qrcode_configid;

	@Schema(description = "角色（null→空串）", example = "")
	public Object role;

	@Schema(description = "职务（null→空串）", example = "")
	public Object salesperson_job;

	@Schema(description = "在职状态（null→0）", example = "1")
	public Object employee_status;

	@Schema(description = "创建时间秒")
	public Object created;

	@Schema(description = "更新时间秒")
	public Object updated;

	@Schema(description = "企微明文 userid")
	public Object work_clear_userid;
}
