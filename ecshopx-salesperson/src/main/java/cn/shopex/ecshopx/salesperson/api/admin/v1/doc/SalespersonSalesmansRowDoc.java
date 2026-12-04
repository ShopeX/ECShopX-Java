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
 * 仅 OpenAPI 文档；店铺导购员列表行（assembleRow，恒 32 键：22 基础下划线 + 10 扩展（含驼峰镜像））。
 * name/mobile 解密明文；**name/mobile 模糊筛选对加密列 like——明文关键词通常不命中**（实现怪癖如实记录）。
 * child_count=企微好友关联计数；children_count=推广员直接下级数；role_name 取 distributor_salesman_role 查无「无角色」。
 */
@Schema(name = "SalespersonSalesmansRow")
public class SalespersonSalesmansRowDoc {

	@Schema(description = "导购员 ID", example = "12")
	public Long salesperson_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（**字符串** trim；空白 → null）", example = "5")
	public String shop_id;

	@Schema(description = "店铺名快照（可 null）", example = "示例门店")
	public String shop_name;

	@Schema(description = "姓名（解密明文；null → 空串）", example = "李四")
	public String name;

	@Schema(description = "手机号（解密明文；null → 空串）", example = "13900139000")
	public String mobile;

	@Schema(description = "人员类型（恒 shopping_guide）", example = "shopping_guide")
	public String salesperson_type;

	@Schema(description = "创建时间（DB 字符串原样）", example = "1764892800")
	public String created_time;

	@Schema(description = "会员用户 ID（null → 0）", example = "1001")
	public Integer user_id;

	@Schema(description = "有效标记（true/false 等；查询排除 delete）", example = "true")
	public String is_valid;

	@Schema(description = "角色值（DB 字符串原样，可 null）", example = "1")
	public String role;

	@Schema(description = "工号（可 null）", example = "")
	public String number;

	@Schema(description = "好友数（DB 值，可 null）", example = "0")
	public Integer friend_count;

	@Schema(description = "头像（可 null）", example = "null")
	public String avatar;

	@Schema(description = "企微 userid（可 null）", example = "null")
	public String work_userid;

	@Schema(description = "企微清除 userid（可 null）", example = "null")
	public String work_clear_userid;

	@Schema(description = "企微配置 ID（可 null）", example = "null")
	public String work_configid;

	@Schema(description = "企微二维码配置 ID（可 null）", example = "null")
	public String work_qrcode_configid;

	@Schema(description = "职务（可 null）", example = "")
	public String salesperson_job;

	@Schema(description = "在职状态（可 null）", example = "1")
	public Integer employee_status;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Long created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Long updated;

	@Schema(description = "导购员名（=name 明文镜像）", example = "李四")
	public String salesman_name;

	@Schema(description = "企微好友关联计数（work_wechat_rel 分组计数）", example = "3")
	public Integer child_count;

	@Schema(description = "推广员直接下级数（无推广员 → 0）", example = "0")
	public Integer children_count;

	@Schema(description = "推广员 ID（无有效推广员 → 0）", example = "0")
	public Long promoter_id;

	@Schema(description = "导购员 ID（驼峰镜像）", example = "12")
	public Long salespersonId;

	@Schema(description = "公司 ID（驼峰镜像）", example = "1")
	public Long companyId;

	@Schema(description = "店铺信息（13 键；shop_id 无效/查无 → 仅 {name:空串}）")
	public SalespersonSalesmansStoreInfoDoc storeInfo;

	@Schema(description = "创建时间（DB 字符串原样，驼峰镜像）", example = "1764892800")
	public String createdTime;

	@Schema(description = "角色名（distributor_salesman_role 映射；查无/非法 → 无角色）", example = "发货管理")
	public String role_name;

	@Schema(description = "人员类型（驼峰镜像）", example = "shopping_guide")
	public String salespersonType;
}
