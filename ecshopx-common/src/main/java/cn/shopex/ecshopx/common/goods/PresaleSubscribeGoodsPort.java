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

package cn.shopex.ecshopx.common.goods;

/** 预售开售订阅：商品存在性与名称解析（ECX-11314）。 */
public interface PresaleSubscribeGoodsPort {

	boolean goodsExists(long companyId, long goodsId);

	String resolveGoodsName(long companyId, long goodsId, String acceptLanguageHeader);

	/**
	 * 小程序 {@code subpages/item/espier-detail} 所需 query：{@code id}=默认 SKU 的 {@code default_item_id}、{@code dtid}=分销商 ID。
	 *
	 * @return 无可用 SKU 时 null
	 */
	PresaleSubscribeWxaDetailLink resolveWxaDetailLink(long companyId, long goodsId);
}
