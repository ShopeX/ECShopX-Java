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
 * 仅 OpenAPI 文档；售后消费者回寄成功信封（标准 ApiResult）。
 * **data 多态**：单条 → 详情聚合（同 GET info：主表 35 键 + 附加键，见 AftersalesFrontInfoData，progress=2、sendback_data 已写入）；批量 → 该聚合的数组；空批量 → []。
 * 副作用（事务）：主表/明细 progress=2 + sendback_data{corp_code,logi_no,receiver_address,receiver_mobile} + update_time + 过程日志；提交后重载聚合 → logi dispatch + 待确认通知 job + 聚水潭/旺店通 ERP 发布。
 */
@Schema(name = "AftersalesFrontSendbackSuccessEnvelope")
public class AftersalesFrontSendbackSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "单条 → 详情聚合（见 AftersalesFrontInfoData）；批量 → 聚合数组；空批量 → []", oneOf = {AftersalesFrontInfoDataDoc.class})
	public Object data;
}
