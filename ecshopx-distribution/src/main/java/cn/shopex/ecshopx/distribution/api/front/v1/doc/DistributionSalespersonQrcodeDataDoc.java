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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；单门店导购二维码 data（emptyResult 恒 6 键基础形态）。**营销中心透传**：members.store.salesperson.qrcode.single 返回非空 → 其全部键 putAll 覆盖（动态键，代码可证固定键即本 6 键；样例值形态见 example）；work_qrcode 非空且 salesperson_avatar 空 → 回填企微配置 avatar_url + salesperson_common_name=客服。店铺无/shop_code 空/营销中心异常 → 6 键空串形态（bg_avatar_url 取企微配置）。
 */
@Schema(name = "DistributionSalespersonQrcodeData")
public class DistributionSalespersonQrcodeDataDoc {

	@Schema(description = "企微导购二维码 URL（无 → 空串）", example = "https://work.weixin.qq.com/ca/abc123")
	public String work_qrcode;

	@Schema(description = "企微联系我配置 id（无 → 空串）", example = "cfg123")
	public String work_qrcode_configid;

	@Schema(description = "导购名（无 → 空串）", example = "张三")
	public String salesperson_name;

	@Schema(description = "导购头像（空且有二维码 → 企微配置 avatar_url）", example = "https://cdn.example.com/avatar.png")
	public String salesperson_avatar;

	@Schema(description = "导购通用名（回填时恒 客服）", example = "客服")
	public String salesperson_common_name;

	@Schema(description = "背景头像 URL（企微配置 bg_avatar_url，异常 → 空串）", example = "https://cdn.example.com/bg.png")
	public String bg_avatar_url;
}
