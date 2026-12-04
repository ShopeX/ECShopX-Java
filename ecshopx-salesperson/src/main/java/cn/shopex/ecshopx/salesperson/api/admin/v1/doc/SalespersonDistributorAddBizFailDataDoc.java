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
 * 仅 OpenAPI 文档；新增店铺导购员业务/参数失败 data（message + status_code 422，无 code 键；fieldErrors 不外露）。
 */
@Schema(name = "SalespersonDistributorAddBizFailData")
public class SalespersonDistributorAddBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：请填写手机号 / 请填写导购员姓名 / 请选择导购员所属店铺（distributor_id 缺失/全空白）/"
			+ " 当前手机号还不是会员 / 店铺未开启业务员配置！（店铺 id 非法/查无）/ 当前会员已添加！（同店同会员重复）/ 当前手机号已绑定（同店同手机号重复）",
			example = "当前会员已添加！")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
