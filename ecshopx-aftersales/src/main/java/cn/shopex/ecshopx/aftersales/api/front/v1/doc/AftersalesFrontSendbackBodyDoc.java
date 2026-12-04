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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后消费者回寄请求体（@FlexibleBody(required=false)：query/form 折叠 + body putAll；非法 JSON 不报错 → null）。
 * 双分支：aftersales_data 为非 null List/数组 → **批量**（空数组 → data=[]；元素须标量售后单号，逐个执行；共享 corp_code/logi_no；user_id 取 body 否则 JWT）；否则单条（aftersales_bn 必填；**user_id 恒被 JWT 覆盖**）。
 * company_id 恒 JWT（controller parseLongStrict → 嵌入 400 企业ID必填）。校验 BadRequest → **嵌入 400 全角逗号拼接**：售后单号必填/企业ID必填/用户ID必填/物流公司不能为空/物流单号不能为空,运单号不能小于6,运单号不能大于20。
 * **logi_no 实际长度校验 6..30（文案写 20，代码上限 30）**。loose-empty（0/"0"/false 视为空）。receiver_address/receiver_mobile 可选（落库 sendback_data）。
 */
@Schema(name = "AftersalesFrontSendbackBody")
public class AftersalesFrontSendbackBodyDoc {

	@Schema(description = "售后单号（单条必填；loose-empty → 400 售后单号必填）", example = "202601010001")
	public Object aftersales_bn;

	@Schema(description = "批量售后单号数组（提供非 null 数组即批量分支；空数组 → 成功 data=[]；元素标量）", example = "[202601010001,202601010002]")
	public Object aftersales_data;

	@Schema(description = "物流公司编码（必填；loose-empty → 400 物流公司不能为空）", requiredMode = Schema.RequiredMode.REQUIRED, example = "SF")
	public String corp_code;

	@Schema(description = "物流单号（必填；trim 长度 6..30，**文案写 20 代码上限 30**）", requiredMode = Schema.RequiredMode.REQUIRED, example = "SF1234567890")
	public String logi_no;

	@Schema(description = "收件地址（可选；落库 sendback_data.receiver_address；缺省空串）")
	public String receiver_address;

	@Schema(description = "收件手机号（可选；落库 sendback_data.receiver_mobile；缺省空串）")
	public String receiver_mobile;

	@Schema(description = "会员 id（**批量分支生效**：body 提供则用之，否则 JWT；单条分支恒被 JWT 覆盖）", example = "1001")
	public Object user_id;
}
