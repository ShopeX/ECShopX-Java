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
 * 仅 OpenAPI 文档；添加运费模板请求体（ShippingTemplateController.createShippingTemplates:112-138，merged=query/form+body，body 覆盖；
 * company_id/distributor_id/supplier_id 由 JWT 强制覆写）。校验证据 ShippingTemplateAdminCreateService.formatCityData:234-330：
 * name **必填** trim 非空（否则 422「模板名称不能为空!」；默认语言下同公司/店铺/供应商重名 → 422「运费模板已存在」）；
 * valuation **必填** 1 重量/2 件数/3 金额/4 体积（否则 422「计价方式参数存在问题」）；
 * is_free/status 可选 0/1（缺省 0；其他值 → 422「是否包邮参数存在问题」/「是否启用参数存在问题」）；
 * is_free=1 → 仅 nopost_conf 生效（fee/free_conf 忽略）；
 * valuation 1/2/4 且非包邮 → fee_conf **必填数组**（首行默认运费 add_fee/add_standard/start_fee/start_standard 必填〔文案见字段〕，
 * 后续行 area 须数组）；valuation=3 → fee_conf 可选（rules 上下限 down>up 否则 422「运费金额上下限不合理」）；
 * free_conf 可选数组（valuation 1 重量 inweight / 2 件数 upquantity / 4 体积 upvolume；每行 freetype **必填 1..3**，
 * 否则 422「包邮条件参数错误」；后续行 area 须数组否则 422「地区格式错误」）。
 * 语言：country_code query 优先 / Accept-Language header（CountryCodeLocaleFilter）→ name 写对应语言切片。
 */
@Schema(name = "OrdersShippingTemplateCreateBody")
public class OrdersShippingTemplateCreateBodyDoc {

	@Schema(description = "模板名称（**必填**；trim 空白 → 422「模板名称不能为空!」；默认语言重名 → 422「运费模板已存在」；非默认语言写语言切片）", example = "全国包邮模板")
	public Object name;

	@Schema(description = "计价方式（**必填**：1 重量 / 2 件数 / 3 金额 / 4 体积；其他 → 422「计价方式参数存在问题」）", example = "1")
	public Object valuation;

	@Schema(description = "是否包邮（可选 0/1，缺省 0；其他值 → 422「是否包邮参数存在问题」；1 → 仅 nopost_conf 生效）", example = "0")
	public Object is_free;

	@Schema(description = "是否启用（可选 0/1，缺省 0；其他值 → 422「是否启用参数存在问题」）", example = "1")
	public Object status;

	@Schema(description = "不配送区域（可选；List/Map 原样 JSON 序列化，其他值 → []）", example = "[\"西藏\"]")
	public Object nopost_conf;

	@Schema(description = "运费配置（valuation 1/2/4 且非包邮时**必填数组**；valuation 3 可选〔rules 结构〕；缺失/非数组 → 422「fee_conf 格式错误」")
	public List<OrdersShippingTemplateFeeConfRowDoc> fee_conf;

	@Schema(description = "包邮条件配置（可选数组；valuation 1/2/4 时生效；非数组 → 422「free_conf 格式错误」）")
	public List<OrdersShippingTemplateFreeConfRowDoc> free_conf;

	/** 运费配置行（valuation 1/2/4）。证据：fillFeeConfWeightNumberVolume:413-453；valuation 3 行为 {area?,rules:[{up,down,basefee}]}（fillFeeConfMoney:542-595）。 */
	@Schema(name = "OrdersShippingTemplateFeeConfRow")
	public static class OrdersShippingTemplateFeeConfRowDoc {

		@Schema(description = "配送区域（**非首行必填数组**；缺失/非数组 → 422「地区格式错误」；首行忽略=默认运费）", example = "[\"上海\",\"北京\"]")
		public List<Object> area;

		@Schema(description = "首件/首重运费（**必填**非空；缺失 → 422「默认运费必填」）", example = "10")
		public Object add_fee;

		@Schema(description = "首件/首重标准（**必填**非空；缺失 → 422「默认运费必填」）", example = "1")
		public Object add_standard;

		@Schema(description = "续件/续重运费（**必填**非空；缺失 → 422「增件运费必填」）", example = "5")
		public Object start_fee;

		@Schema(description = "续件/续重标准（**必填**非空；缺失 → 422「增件运费必填」）", example = "1")
		public Object start_standard;

		@Schema(description = "金额阶梯规则（仅 valuation=3；元素 {up 上限,down 下限,basefee 基础运费〔空 → 0〕}；down 非空时须 down>up 否则 422「运费金额上下限不合理」）", example = "[{\"up\":\"100\",\"down\":\"0\",\"basefee\":\"10\"}]")
		public List<Object> rules;
	}

	/** 包邮条件行。证据：fillFreeConfWeight/Number/Volume:455-540 + requireFreetype:597-613。 */
	@Schema(name = "OrdersShippingTemplateFreeConfRow")
	public static class OrdersShippingTemplateFreeConfRowDoc {

		@Schema(description = "配送区域（**非首行必填数组**；缺失/非数组 → 422「地区格式错误」；首行忽略=默认条件）", example = "[\"上海\"]")
		public List<Object> area;

		@Schema(description = "包邮条件类型（**必填 1..3**；缺失/越界 → 422「包邮条件参数错误」）", example = "1")
		public Object freetype;

		@Schema(description = "满重量包邮阈值（valuation=1；原样透传）", example = "5")
		public Object inweight;

		@Schema(description = "满件数包邮阈值（valuation=2；原样透传）", example = "3")
		public Object upquantity;

		@Schema(description = "满体积包邮阈值（valuation=4；原样透传）", example = "2")
		public Object upvolume;

		@Schema(description = "满金额包邮阈值（各 valuation 通用；原样透传）", example = "99")
		public Object upmoney;
	}
}