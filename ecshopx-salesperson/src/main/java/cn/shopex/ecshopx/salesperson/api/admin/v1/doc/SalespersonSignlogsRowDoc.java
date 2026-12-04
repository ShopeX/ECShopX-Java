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
 * 仅 OpenAPI 文档；签到记录行（toRow，恒 10 键）。created/updated 为 **yyyy-MM-dd HH:mm:ss 文本（系统时区；null → 空串）**；
 * sign_type 中文映射（signin=签到/signout=签退/forceout=被动签退/其他原样）；name/mobile 解密明文（人员查无 → 空串）。
 */
@Schema(name = "SalespersonSignlogsRow")
public class SalespersonSignlogsRowDoc {

	@Schema(description = "记录 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "导购员 ID（可 null）", example = "12")
	public Long salesperson_id;

	@Schema(description = "店铺 ID（缺省 0）", example = "5")
	public Long distributor_id;

	@Schema(description = "签到类型（签到/签退/被动签退；其他原样；null → 空串）", example = "签到")
	public String sign_type;

	@Schema(description = "签到时间（yyyy-MM-dd HH:mm:ss **系统时区**；null → 空串）", example = "2026-12-04 09:00:00")
	public String created;

	@Schema(description = "更新时间（同上格式）", example = "")
	public String updated;

	@Schema(description = "导购员名（解密明文；查无 → 空串）", example = "李四")
	public String name;

	@Schema(description = "手机号（解密明文；查无 → 空串）", example = "13900139000")
	public String mobile;

	@Schema(description = "店铺名（简表命中；查无 → 空串）", example = "示例门店")
	public String shop_name;
}
