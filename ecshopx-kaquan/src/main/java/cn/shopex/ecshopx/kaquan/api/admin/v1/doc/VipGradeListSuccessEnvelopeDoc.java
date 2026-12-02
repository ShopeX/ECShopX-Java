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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取付费会员等级卡列表成功信封（标准 ApiResult，VipGradeController.listDataVipGrade）。
 * **data 直接为行数组**；无数据时空数组；固定第 1 页、每页 100 条、created 升序；
 * is_disabled=false 时仅未禁用行，否则全部。只读。
 */
@Schema(name = "VipGradeListSuccessEnvelope")
public class VipGradeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "付费会员等级卡行数组（无数据时空数组）")
	public List<VipGradeListRowDoc> data;
}