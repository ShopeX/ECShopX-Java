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
 * 仅 OpenAPI 文档；H5 会员等级列表(newlist)成功信封（标准 ApiResult，front VipGradeController.listDataVipGradeNewlist）。
 * 证据：与 /wxapp/vipgrades/list 同一 loadWxappVipGradeRows（15 键行 + price_list 真值过滤），
 * 外包 data={list,cur}；cur=toCurResponseMap（snake_case 8 键，null 省略，rate 整数值输出 JSON 整数）。
 * 无等级 → list=[]（cur 仍返回）。只读。
 */
@Schema(name = "KaquanFrontVipGradeNewlistSuccessEnvelope")
public class KaquanFrontVipGradeNewlistSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（2 键）")
	public KaquanFrontVipGradeNewlistDataDoc data;

	@Schema(name = "KaquanFrontVipGradeNewlistData")
	public static class KaquanFrontVipGradeNewlistDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "付费会员等级行数组（15 键；price_list 已过滤零价格项；无等级 → []）"),
				schema = @Schema(implementation = KaquanFrontVipGradeRowDoc.class))
		public List<KaquanFrontVipGradeRowDoc> list;

		@Schema(description = "公司默认币种（snake_case 8 键，null 省略；无币种行 → {}）")
		public KaquanFrontCurDoc cur;
	}
}