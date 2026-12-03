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
import java.util.ArrayList;
import java.util.List;

/**
 * 仅 OpenAPI 文档；分类税率列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * CategoryTaxRateController.getTaxRateList:94-119）。data 恒 2 键 {list,total_count}
 * （CategoryTaxRateAdminListService.getTaxRateList:47-109）：
 * total_count=当前页行数 list.size()（**非全局总数**，现实现无 COUNT 查询）；
 * list 元素恒 9 键 = CategoryTaxRateRepository.rowMapFrom:139-150 的 8 键行视图
 * + sales_party_info（:98-103：sales_party_id 解析数字后查 invoice_seller
 * （InvoiceSellerRepository.selectSellerRowsByIdsOrderByIdDescLimit20:86-100，IN ids ORDER BY id DESC LIMIT 20，
 * 现实现未附加 company_id 条件），命中 → 13 键销售方对象（toRowMap:102-118，类型证据 InvoiceSeller 域）；
 * 查无/非数字 → [] 空数组）；list 为空时无行元素（{list:[],total_count:0}）。
 * 分页/过滤（CategoryTaxRateRepository.selectTaxRateListPage:118-137）：company_id + sales_party_id LIKE %v%
 * + tax_rate_type 精确，ORDER BY id DESC，LIMIT page_size OFFSET (page-1)*page_size。
 * 副作用：无（只读 SELECT；GET 不触发 @ShopLog；无异步/第三方）。@Activated(routeAlias="get.category.taxrate.list")。
 */
@Schema(name = "OrdersCategoryTaxRateListSuccessEnvelope")
public class OrdersCategoryTaxRateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（恒 2 键）")
	public OrdersCategoryTaxRateListDataDoc data;

	@Schema(name = "OrdersCategoryTaxRateListData")
	public static class OrdersCategoryTaxRateListDataDoc {

		@Schema(description = "当前页税率行（每行恒 9 键；空页为 []）")
		public List<OrdersCategoryTaxRateListRowDoc> list;

		@Schema(description = "当前页行数（list.size()，**非全局总数**，现实现无 COUNT 查询）", example = "1")
		public Integer total_count;
	}

	/** 行视图 9 键。证据：CategoryTaxRateRepository.rowMapFrom:139-150 + ListService sales_party_info:98-103。 */
	@Schema(name = "OrdersCategoryTaxRateListRow")
	public static class OrdersCategoryTaxRateListRowDoc {

		@Schema(description = "自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "销售方 ID（invoice_seller.id 的字符串形式；非数字时 sales_party_info 为 []）", example = "1")
		public String sales_party_id;

		@Schema(description = "税率分类：ALL 全部商品 / SPECIFIED 指定分类", example = "SPECIFIED")
		public String tax_rate_type;

		@Schema(description = "分类 ID 数组 JSON 文本（如 \"[1,2]\"；可 null）", nullable = true, example = "[1,2]")
		public String category_ids;

		@Schema(description = "发票税率（原值，含 %）", example = "13%")
		public String invoice_tax_rate;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created_at;

		@Schema(description = "更新时间（Unix 秒；可 null）", nullable = true, example = "1700000000")
		public Integer updated_at;

		@Schema(
				description = "销售方信息：sales_party_id 数字且 invoice_seller 命中 → 13 键对象（见 OrdersCategoryTaxRateListSellerInfo）；"
						+ "查无/非数字 → [] 空数组（见 OrdersCategoryTaxRateListSellerInfoEmptyArray）",
				oneOf = {
					OrdersCategoryTaxRateListSellerInfoDoc.class,
					OrdersCategoryTaxRateListSellerInfoEmptyArrayDoc.class
				})
		public Object sales_party_info;
	}

	/** 销售方对象 13 键。证据：InvoiceSellerRepository.toRowMap:102-118；类型见 InvoiceSeller 域 invoice_seller。 */
	@Schema(name = "OrdersCategoryTaxRateListSellerInfo")
	public static class OrdersCategoryTaxRateListSellerInfoDoc {

		@Schema(description = "销售方自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "开票人", example = "张三")
		public String seller_name;

		@Schema(description = "收款人", example = "李四")
		public String payee;

		@Schema(description = "复核人", example = "王五")
		public String reviewer;

		@Schema(description = "销售方名称", example = "示例科技有限公司")
		public String seller_company_name;

		@Schema(description = "销售方税号", example = "91310000MA1FL0000X")
		public String seller_tax_no;

		@Schema(description = "销售方开户行", example = "示例银行上海分行")
		public String seller_bank_name;

		@Schema(description = "销售方银行账号", example = "6222000000000000")
		public String seller_bank_account;

		@Schema(description = "销售方电话", example = "021-00000000")
		public String seller_phone;

		@Schema(description = "销售方地址", example = "上海市示例路 1 号")
		public String seller_address;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created_at;

		@Schema(description = "更新时间（Unix 秒；可 null）", nullable = true, example = "1700000000")
		public Integer updated_at;
	}

	@Schema(
			name = "OrdersCategoryTaxRateListSellerInfoEmptyArray",
			description = "销售方信息空数组形态：**恒 []**（sales_party_id 非数字或 invoice_seller 查无时 Collections.emptyList()，非对象）")
	public static class OrdersCategoryTaxRateListSellerInfoEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}