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
 * 仅 OpenAPI 文档；门店人员详细信息成功信封（**非 ApiResult：控制器直接返回 {"data":info}，无 code/msg 键**）。
 * data：**id 无效/查无 → 仅 {datapass_block}**；命中 → 22 基础键（name/mobile 解密明文，id 类字符串）+ role + 5 后段
 * + shop_ids/distributor_ids/distributor_id（首个 distributor ID 字符串，**无 → Boolean false**）+ datapass_block
 * + 条件键 store_type（关联最后一条类型）/shopList（微信门店 32 键行）/distributorList（13 键行）/store_name/shop_code（首个 distributor 命中时）。
 * **@DataPass 注解存在但服务未使用 datapassBlock 掩码（仅回显 datapass_block），手机号明文**。只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="shop.salesperson.getinfo")。
 */
@Schema(name = "SalespersonShopsGetinfoSuccessEnvelope")
public class SalespersonShopsGetinfoSuccessEnvelopeDoc {

	@Schema(description = "详情（命中 30+ 键；id 无效/查无仅 datapass_block）")
	public SalespersonShopsGetinfoDataDoc data;

	@Schema(name = "SalespersonShopsGetinfoData")
	public static class SalespersonShopsGetinfoDataDoc {

		@Schema(description = "脱敏开关回显（0/1；恒有）", example = "0")
		public Integer datapass_block;

		@Schema(description = "【条件键：命中】人员 ID（**字符串**）", example = "12")
		public String salesperson_id;

		@Schema(description = "【条件键】姓名（解密明文；null → 空串）", example = "王五")
		public String name;

		@Schema(description = "【条件键】手机号（解密明文；null → 空串）", example = "13700137000")
		public String mobile;

		@Schema(description = "【条件键】创建时间（DB 字符串；缺失由 created 格式化）", example = "1764892800")
		public Object created_time;

		@Schema(description = "【条件键】人员类型（admin/shopping_guide）", example = "admin")
		public String salesperson_type;

		@Schema(description = "【条件键】公司 ID（**字符串**）", example = "1")
		public String company_id;

		@Schema(description = "【条件键】用户 ID（**字符串**）", example = "1001")
		public String user_id;

		@Schema(description = "【条件键】下级数（null → 0）", example = "0")
		public Integer child_count;

		@Schema(description = "【条件键】有效标记（null → 空串）", example = "true")
		public String is_valid;

		@Schema(description = "【条件键】门店 ID（字符串 trim；空白 → null）", example = "5")
		public String shop_id;

		@Schema(description = "【条件键】门店名快照（可 null）", example = "示例门店")
		public String shop_name;

		@Schema(description = "【条件键】工号（null → 空串）", example = "")
		public String number;

		@Schema(description = "【条件键】好友数（null → 0）", example = "0")
		public Integer friend_count;

		@Schema(description = "【条件键】头像（可 null）", example = "null")
		public String avatar;

		@Schema(description = "【条件键】企微 userid（可 null）", example = "null")
		public String work_userid;

		@Schema(description = "【条件键】企微配置 ID（可 null）", example = "null")
		public String work_configid;

		@Schema(description = "【条件键】企微二维码配置 ID（可 null）", example = "null")
		public String work_qrcode_configid;

		@Schema(description = "【条件键】角色（DB 字符串原样；null → 空串）", example = "1")
		public String role;

		@Schema(description = "【条件键】职务（null → 空串）", example = "")
		public String salesperson_job;

		@Schema(description = "【条件键】在职状态（null → 0）", example = "1")
		public Integer employee_status;

		@Schema(description = "【条件键】创建时间（Unix 秒）", example = "1764892800")
		public Long created;

		@Schema(description = "【条件键】更新时间（Unix 秒，可 null）", example = "null")
		public Long updated;

		@Schema(description = "【条件键】企微清除 userid（可 null）", example = "null")
		public String work_clear_userid;

		@Schema(description = "【条件键】关联类型（**关联遍历最后一条的 store_type**：shop/distributor；无关联不出现）", example = "distributor")
		public String store_type;

		@Schema(description = "【条件键】微信门店关联 ID 数组（store_type=shop）", example = "[]")
		public java.util.List<Long> shop_ids;

		@Schema(description = "【条件键】店铺关联 ID 数组（store_type=distributor）", example = "[5]")
		public java.util.List<Long> distributor_ids;

		@Schema(description = "【条件键】首个店铺 ID（**字符串；无 → Boolean false**）", example = "5")
		public Object distributor_id;

		@Schema(description = "【条件键：shop_ids 非空】微信门店数组（32 键；wx_shop_id DESC）")
		public java.util.List<SalespersonShopsGetinfoWxShopDoc> shopList;

		@Schema(description = "【条件键：distributor_ids 非空】店铺简表数组（13 键；distributor_id ASC）")
		public java.util.List<SalespersonShopsGetinfoEasyRowDoc> distributorList;

		@Schema(description = "【条件键：有首个店铺】店铺名（简表命中；查无 → 空串）", example = "示例门店")
		public String store_name;

		@Schema(description = "【条件键：有首个店铺】店铺编码（同上）", example = "S001")
		public String shop_code;
	}
}
