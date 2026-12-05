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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购加购成功信封（标准 ApiResult；data 三形态：DB 行 / []（删除）/ fastbuy 回显；空数组形态见 example）。
 */
@Schema(name = "EmployeeCartAddSuccessEnvelope")
public class EmployeeCartAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "三形态：DB 行对象（新增/累加/覆盖）/ 空数组 []（num≤0 删除已有行）/ fastbuy 缓存回显对象",
			oneOf = {EmployeeCartAddRowDoc.class, EmployeeCartFastBuyDataDoc.class})
	public Object data;
}
