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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置店铺收款主体请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DistributorController.setPaymentSubject} + {@code parsePaymentSubject}。
 * payment_subject：0（平台）/1（店铺）；String "0"/"1" 或可解析为 0.0/1.0、Boolean false/true、Number 0/1 均合法；
 * 缺失/null/空串 → SqlBug（嵌入 500 SQLSTATE 文案）；其他非法 → 嵌入 422 payment_subject参数错误。
 */
@Schema(name = "DistributionPaymentSubjectSetBody", description = "设置店铺收款主体请求体（payment_subject 0/1）")
public class DistributionPaymentSubjectSetBodyDoc {

	@Schema(description = "收款主体（0 平台 / 1 店铺；缺失/null/空串 → 嵌入 500；非法 → 嵌入 422）", example = "1")
	public Object payment_subject;
}