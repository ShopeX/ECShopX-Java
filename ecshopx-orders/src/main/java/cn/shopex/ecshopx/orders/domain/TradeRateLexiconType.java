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

package cn.shopex.ecshopx.orders.domain;

/** 评价词库词条类型（trade_rate_lexicon.word_type） */
public final class TradeRateLexiconType {

	public static final String TAG = "TAG";
	public static final String FORBIDDEN = "FORBIDDEN";
	public static final String SENSITIVE = "SENSITIVE";

	private TradeRateLexiconType() {}

	public static boolean isValid(String type) {
		return TAG.equals(type) || FORBIDDEN.equals(type) || SENSITIVE.equals(type);
	}

	public static boolean isTag(String type) {
		return TAG.equals(type);
	}
}
