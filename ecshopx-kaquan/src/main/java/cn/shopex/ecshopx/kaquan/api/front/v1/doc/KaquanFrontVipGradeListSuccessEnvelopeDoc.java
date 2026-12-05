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
 * 仅 OpenAPI 文档；H5 会员等级列表成功信封（标准 ApiResult，front VipGradeController.listDataVipGrade）。
 * 证据：**data 直接为行数组**（无包裹对象）——loadWxappVipGradeRows = listVipGradesForWxappMembercardGrades
 * （仅未禁用，created 升序前 100，15 键行）+ **applyVipGradePriceListFilter：price_list 非空列表时仅保留 price 真值项**
 * （Boolean true / 数值非 0 非 NaN / 字符串非空非 "0"；其余元素剔除；price_list null/非列表/空列表不处理）。
 * 无等级 → data=[]。只读。
 */
@Schema(name = "KaquanFrontVipGradeListSuccessEnvelope")
public class KaquanFrontVipGradeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(arraySchema = @Schema(description = "付费会员等级行数组（15 键；price_list 已过滤零价格项；无等级 → []）"),
			schema = @Schema(implementation = KaquanFrontVipGradeRowDoc.class))
	public List<KaquanFrontVipGradeRowDoc> data;
}