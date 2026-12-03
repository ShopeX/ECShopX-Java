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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新运费模板请求体（ShippingTemplateController.updateShippingTemplates:142-170，merged=query/form+body，body 覆盖）。
 * 键集合与校验与创建端点共用 formatCityData（name/valuation 必填、is_free/status 0/1、fee/free_conf 结构校验，
 * 见 OrdersShippingTemplateCreateBody）；**更新特有**（ShippingTemplateAdminCreateService.updateShippingTemplates:128-210）：
 * 四键（template_id/company_id/distributor_id/supplier_id）查无 → 422「运费模板未创建」；
 * **valuation 归一后须与存储一致（缺省存 \"1\"）→ 否则 422「计价方式不能修改」**；
 * 默认语言改名且他行重名 → 422「运费模板已存在」；非默认语言**不改主表 name**（仅语言切片）；
 * UPDATE 0 行 → 422「未查询到更新数据」。nopost_conf 恒覆写（缺失 → []）；is_free/valuation/fee_conf/free_conf 按键存在覆写。
 */
@Schema(name = "OrdersShippingTemplateUpdateBody")
public class OrdersShippingTemplateUpdateBodyDoc {

	@Schema(description = "模板名称（**必填**；trim 空白 → 422「模板名称不能为空!」；默认语言改名重名 → 422「运费模板已存在」；非默认语言仅写语言切片不改主表）", example = "全国模板V2")
	public Object name;

	@Schema(description = "计价方式（**必填** 1/2/3/4；**归一后须与存储值一致，否则 422「计价方式不能修改」**）", example = "1")
	public Object valuation;

	@Schema(description = "是否包邮（可选 0/1 缺省 0；越界 → 422「是否包邮参数存在问题」；键存在时覆写）", example = "0")
	public Object is_free;

	@Schema(description = "是否启用（可选 0/1 缺省 0；越界 → 422「是否启用参数存在问题」；恒覆写）", example = "1")
	public Object status;

	@Schema(description = "不配送区域（可选；**恒覆写**：List/Map JSON 序列化，缺失/其他值 → []）", example = "[]")
	public Object nopost_conf;

	@Schema(description = "运费配置（valuation 1/2/4 非包邮时**必填数组**，结构/校验同创建端点；键存在时覆写）")
	public List<OrdersShippingTemplateCreateBodyDoc.OrdersShippingTemplateFeeConfRowDoc> fee_conf;

	@Schema(description = "包邮条件配置（可选数组，结构/校验同创建端点；键存在时覆写）")
	public List<OrdersShippingTemplateCreateBodyDoc.OrdersShippingTemplateFreeConfRowDoc> free_conf;
}