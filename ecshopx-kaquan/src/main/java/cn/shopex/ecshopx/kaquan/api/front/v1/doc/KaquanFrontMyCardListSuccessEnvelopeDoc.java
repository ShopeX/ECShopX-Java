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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 我的卡券列表成功信封（标准 ApiResult，front UserDiscountController.getMyUserCardList）。
 * 证据：{@code UserDiscountMyUserCardListService.build}——**双形态**：
 * total=0 → 仅 {list:[],total_count:0}（**无 count/cur 键**）；
 * 命中 → {list,total_count（Long，DISTINCT id 计数）,count（4 键分类计数，忽略 card_type 过滤但保留其他过滤）,cur（默认币种，camelCase，null 值键省略）}。
 * 排序 end_date ASC, id DESC。只读。
 */
@Schema(name = "KaquanFrontMyCardListSuccessEnvelope")
public class KaquanFrontMyCardListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（命中 4 键；空形态仅 list/total_count）")
	public KaquanFrontMyCardListDataDoc data;

	@Schema(name = "KaquanFrontMyCardListData")
	public static class KaquanFrontMyCardListDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "我的卡券行列表（end_date ASC, id DESC）"),
				schema = @Schema(implementation = KaquanFrontMyCardRowDoc.class))
		public List<KaquanFrontMyCardRowDoc> list;

		@Schema(description = "总条数（Long，DISTINCT id 计数，含当前过滤）", example = "5")
		public Long total_count;

		@Schema(description = "分类计数（**仅命中形态**；忽略 card_type 过滤、保留 status/scope/source 过滤）")
		public CountDoc count;

		@Schema(description = "公司默认币种（**仅命中形态**；camelCase 键，null 值省略）")
		public CurDoc cur;
	}

	@Schema(name = "KaquanFrontMyCardCount", description = "分类计数 4 键")
	public static class CountDoc {

		@Schema(description = "全部类型总数", example = "5")
		public Long total;

		@Schema(description = "折扣券数", example = "1")
		public Long discount;

		@Schema(description = "代金券数", example = "3")
		public Long cash;

		@Schema(description = "新兑换券数", example = "1")
		public Long new_gift;
	}

	@Schema(name = "KaquanFrontMyCardCur", description = "默认币种（currencyToCurMap；null 值键省略）")
	public static class CurDoc {

		@Schema(description = "币种记录 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID（camelCase）", example = "38")
		public Long companyId;

		@Schema(description = "币种名称", example = "中国人民币")
		public String title;

		@Schema(description = "币种代码", example = "CNY")
		public String currency;

		@Schema(description = "币种符号", example = "￥")
		public String symbol;

		@Schema(description = "汇率（Double 原值）", example = "1.0")
		public Double rate;

		@Schema(description = "是否默认（布尔）", example = "true")
		public Boolean isDefault;

		@Schema(description = "适用平台（缺省 normal）", example = "normal")
		public String usePlatform;
	}
}