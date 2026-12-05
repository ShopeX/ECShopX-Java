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
 * 仅 OpenAPI 文档；H5 卡券列表成功信封（标准 ApiResult，front DiscountCardController.getDiscountCardList）。
 * 证据：{@code DiscountCardWxappGetCardListService.build}——data 恒 3 键：
 * total_count（**字符串**，String.valueOf(total)）、pagers={total:同字符串}、list=行数组（行键集见 KaquanFrontCardListRow）。
 * 无命中 → total_count="0"、list=[]。只读。
 */
@Schema(name = "KaquanFrontCardListSuccessEnvelope")
public class KaquanFrontCardListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（3 键）")
	public KaquanFrontCardListDataDoc data;

	@Schema(name = "KaquanFrontCardListData")
	public static class KaquanFrontCardListDataDoc {

		@Schema(description = "总条数（**字符串**）", example = "12")
		public String total_count;

		@Schema(description = "分页信息（仅 total 一键，字符串，与 total_count 同值）")
		public PagersDoc pagers;

		@ArraySchema(arraySchema = @Schema(description = "卡券行列表"),
				schema = @Schema(implementation = KaquanFrontCardListRowDoc.class))
		public List<KaquanFrontCardListRowDoc> list;
	}

	@Schema(name = "KaquanFrontCardListPagers")
	public static class PagersDoc {

		@Schema(description = "总条数（字符串）", example = "12")
		public String total;
	}
}